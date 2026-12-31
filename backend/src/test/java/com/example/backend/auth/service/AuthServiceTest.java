package com.example.backend.auth.service;

import com.example.backend.auth.dto.request.LoginRequest;
import com.example.backend.auth.dto.request.RefreshTokenRequest;
import com.example.backend.auth.dto.request.RegisterRequest;
import com.example.backend.auth.dto.response.AuthResponse;
import com.example.backend.config.DemoAdminAccount;
import com.example.backend.exception.EmailAlreadyExistsException;
import com.example.backend.exception.InvalidPasswordException;
import com.example.backend.exception.InvalidTokenException;
import com.example.backend.security.JwtService;
import com.example.backend.user.entity.Role;
import com.example.backend.user.entity.User;
import com.example.backend.user.repository.UserRepository;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private DemoAdminAccount demoAdminAccount;
    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesUserWithUserRoleAndBothTokens() {
        RegisterRequest request = RegisterRequest.builder()
                .name("María")
                .email("maria@example.com")
                .password("password123")
                .build();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(7L);
            return user;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");

        AuthResponse response = authService.register(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(Role.USER, response.getUser().getRole());
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerRejectsAnExistingEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .email("maria@example.com")
                .build();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        assertEquals("Este correo electrónico ya está registrado.", exception.getMessage());
    }

    @Test
    void registerReservesTheConfiguredDemoAdminEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .email("demo@example.com")
                .build();
        when(demoAdminAccount.matches(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginReturnsBothTokensForValidCredentials() {
        User user = user("maria@example.com", "bcrypt-hash");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("access-token");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");

        AuthResponse response = authService.login(new LoginRequest(user.getEmail(), "password123"));

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(user.getEmail(), response.getUser().getEmail());
    }

    @Test
    void loginMarksTheConfiguredDemoAccountAsReadOnly() {
        User user = user("shared-admin@example.com", "bcrypt-hash");
        user.setRole(Role.ADMIN);
        when(demoAdminAccount.matches(user.getEmail())).thenReturn(true);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("access-token");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");

        AuthResponse response = authService.login(new LoginRequest(user.getEmail(), "password123"));

        assertTrue(response.getUser().isDemoAccount());
    }

    @Test
    void loginUsesTheSameGenericErrorForUnknownEmailsAndWrongPasswords() {
        LoginRequest request = new LoginRequest("unknown@example.com", "wrong-password");
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        InvalidPasswordException exception = assertThrows(
                InvalidPasswordException.class,
                () -> authService.login(request)
        );

        assertEquals(
                "El correo electrónico o la contraseña son incorrectos.",
                exception.getMessage()
        );
    }

    @Test
    void loginUsesTheSameGenericErrorForAnIncorrectPassword() {
        User user = user("maria@example.com", "bcrypt-hash");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", user.getPassword())).thenReturn(false);

        InvalidPasswordException exception = assertThrows(
                InvalidPasswordException.class,
                () -> authService.login(new LoginRequest(user.getEmail(), "wrong-password"))
        );

        assertEquals(
                "El correo electrónico o la contraseña son incorrectos.",
                exception.getMessage()
        );
    }

    @Test
    void refreshReturnsANewAccessTokenForTheTokenOwner() {
        User user = user("maria@example.com", "bcrypt-hash");
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("valid-refresh-token");
        when(jwtService.extractUsername(request.getRefreshToken())).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid(request.getRefreshToken(), user)).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("new-access-token");

        AuthResponse response = authService.refreshToken(request);

        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("valid-refresh-token", response.getRefreshToken());
        assertEquals(user.getEmail(), response.getUser().getEmail());
    }

    @Test
    void refreshRejectsMalformedTokensWithoutLeakingParserErrors() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("malformed");
        when(jwtService.extractUsername("malformed"))
                .thenThrow(new MalformedJwtException("invalid token details"));

        InvalidTokenException exception = assertThrows(
                InvalidTokenException.class,
                () -> authService.refreshToken(request)
        );

        assertEquals("La sesión venció. Iniciá sesión nuevamente.", exception.getMessage());
    }

    private User user(String email, String password) {
        User user = new User();
        user.setId(7L);
        user.setName("María");
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(Role.USER);
        return user;
    }
}
