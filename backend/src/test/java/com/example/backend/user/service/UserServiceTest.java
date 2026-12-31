package com.example.backend.user.service;

import com.example.backend.config.DemoAdminAccount;
import com.example.backend.exception.DemoAccountReadOnlyException;
import com.example.backend.user.dto.request.UpdateProfileRequest;
import com.example.backend.user.dto.request.UpdateUserRequest;
import com.example.backend.user.entity.Role;
import com.example.backend.user.entity.User;
import com.example.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    private static final String DEMO_EMAIL = "shared-admin@example.com";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private DemoAdminAccount demoAdminAccount;
    @InjectMocks
    private UserService userService;

    @Test
    void demoAccountCannotChangeItsProfile() {
        User demoUser = demoUser();
        when(demoAdminAccount.matches(DEMO_EMAIL)).thenReturn(true);
        when(userRepository.findByEmail(DEMO_EMAIL)).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.updateProfile(DEMO_EMAIL,
                        new UpdateProfileRequest("Nuevo nombre", DEMO_EMAIL))
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void demoAccountCannotChangeItsPassword() {
        User demoUser = demoUser();
        when(demoAdminAccount.matches(DEMO_EMAIL)).thenReturn(true);
        when(userRepository.findByEmail(DEMO_EMAIL)).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.changePassword(DEMO_EMAIL, "current", "new-password")
        );

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void demoAccountCannotBeModifiedOrDeletedByAnAdministrator() {
        User demoUser = demoUser();
        demoUser.setRole(Role.ADMIN);
        when(demoAdminAccount.matches(DEMO_EMAIL)).thenReturn(true);
        when(userRepository.findById(7L)).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.update(7L, new UpdateUserRequest("Nuevo nombre", DEMO_EMAIL, Role.USER))
        );
        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.delete(7L, "admin@example.com")
        );

        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void userResponsesIdentifyTheDemoAccountForTheFrontend() {
        User demoUser = demoUser();
        when(demoAdminAccount.matches(DEMO_EMAIL)).thenReturn(true);
        when(userRepository.findByEmail(DEMO_EMAIL)).thenReturn(Optional.of(demoUser));

        assertTrue(userService.findByEmail(DEMO_EMAIL).isDemoAccount());
    }

    @Test
    void otherAccountsCanStillBeDeleted() {
        User regularUser = demoUser();
        regularUser.setEmail("customer@example.com");
        when(demoAdminAccount.matches(regularUser.getEmail())).thenReturn(false);
        when(userRepository.findById(7L)).thenReturn(Optional.of(regularUser));

        userService.delete(7L, "admin@example.com");

        verify(userRepository).delete(regularUser);
    }

    @Test
    void demoAdminCannotDeleteOtherAdministratorAccounts() {
        User otherAdmin = demoUser();
        otherAdmin.setEmail("admin@example.com");
        otherAdmin.setRole(Role.ADMIN);
        when(userRepository.findById(7L)).thenReturn(Optional.of(otherAdmin));
        when(demoAdminAccount.matches(otherAdmin.getEmail())).thenReturn(false);
        when(demoAdminAccount.matches(DEMO_EMAIL)).thenReturn(true);

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.delete(7L, DEMO_EMAIL)
        );

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void demoAdminCanDeleteRegularUsers() {
        User regularUser = demoUser();
        regularUser.setEmail("customer@example.com");
        when(userRepository.findById(7L)).thenReturn(Optional.of(regularUser));
        when(demoAdminAccount.matches(regularUser.getEmail())).thenReturn(false);

        userService.delete(7L, DEMO_EMAIL);

        verify(userRepository).delete(regularUser);
    }

    @Test
    void nonDemoAdministratorsCanStillDeleteOtherAdministrators() {
        User otherAdmin = demoUser();
        otherAdmin.setEmail("admin@example.com");
        otherAdmin.setRole(Role.ADMIN);
        when(userRepository.findById(7L)).thenReturn(Optional.of(otherAdmin));
        when(demoAdminAccount.matches(otherAdmin.getEmail())).thenReturn(false);
        when(demoAdminAccount.matches("manager@example.com")).thenReturn(false);

        userService.delete(7L, "manager@example.com");

        verify(userRepository).delete(otherAdmin);
    }

    private User demoUser() {
        User user = new User();
        user.setId(7L);
        user.setName("Demo");
        user.setEmail(DEMO_EMAIL);
        user.setPassword("encoded-password");
        user.setRole(Role.USER);
        return user;
    }
}
