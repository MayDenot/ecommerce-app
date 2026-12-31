package com.example.backend.user.service;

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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    @Test
    void demoAccountCannotChangeItsProfile() {
        User demoUser = demoUser();
        when(userRepository.findByEmail("demo@gmail.com")).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.updateProfile("demo@gmail.com",
                        new UpdateProfileRequest("Nuevo nombre", "demo@gmail.com"))
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void demoAccountCannotChangeItsPassword() {
        User demoUser = demoUser();
        when(userRepository.findByEmail("demo@gmail.com")).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.changePassword("demo@gmail.com", "current", "new-password")
        );

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void demoAccountCannotBeModifiedOrDeletedByAnAdministrator() {
        User demoUser = demoUser();
        when(userRepository.findById(7L)).thenReturn(Optional.of(demoUser));

        assertThrows(
                DemoAccountReadOnlyException.class,
                () -> userService.update(7L, new UpdateUserRequest("Nuevo nombre", "demo@gmail.com", Role.USER))
        );
        assertThrows(DemoAccountReadOnlyException.class, () -> userService.delete(7L));

        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).delete(any(User.class));
    }

    private User demoUser() {
        User user = new User();
        user.setId(7L);
        user.setName("Demo");
        user.setEmail("demo@gmail.com");
        user.setPassword("encoded-password");
        user.setRole(Role.USER);
        return user;
    }
}
