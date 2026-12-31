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
import com.example.backend.user.dto.response.UserResponse;
import com.example.backend.user.entity.Role;
import com.example.backend.user.entity.User;
import com.example.backend.user.mapper.UserMapper;
import com.example.backend.user.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final DemoAdminAccount demoAdminAccount;

    @Transactional
    public AuthResponse register(RegisterRequest dto) {
        if (demoAdminAccount.matches(dto.getEmail()) || userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        User user = UserMapper.registerToEntity(dto);

        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        user.setRole(Role.USER);

        userRepository.save(user);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(toResponse(user))
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(InvalidPasswordException::new);

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new InvalidPasswordException();
        }

        String accessToken = jwtService.generateToken(user);

        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                toResponse(user)
        );

    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest dto) {
        if (dto.getRefreshToken() == null || dto.getRefreshToken().isBlank()) {
            throw new InvalidTokenException();
        }

        try {
            String email = jwtService.extractUsername(dto.getRefreshToken());
            User user = userRepository.findByEmail(email)
                    .orElseThrow(InvalidTokenException::new);

            if (!jwtService.isTokenValid(dto.getRefreshToken(), user)) {
                throw new InvalidTokenException();
            }

            return AuthResponse.builder()
                    .accessToken(jwtService.generateToken(user))
                    .refreshToken(dto.getRefreshToken())
                    .user(toResponse(user))
                    .build();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidTokenException();
        }
    }

    private UserResponse toResponse(User user) {
        return UserMapper.toResponse(user, demoAdminAccount.matches(user.getEmail()));
    }
}
