package com.example.backend.user.service;

import com.example.backend.exception.EmailAlreadyExistsException;
import com.example.backend.exception.DemoAccountReadOnlyException;
import com.example.backend.exception.InvalidPasswordException;
import com.example.backend.exception.SamePasswordException;
import com.example.backend.exception.UserNotFoundException;
import com.example.backend.user.dto.request.UpdateProfileRequest;
import com.example.backend.user.dto.request.UpdateUserRequest;
import com.example.backend.user.dto.request.UserRequest;
import com.example.backend.user.dto.response.UserResponse;
import com.example.backend.user.entity.User;
import com.example.backend.user.mapper.UserMapper;
import com.example.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final String DEMO_ACCOUNT_EMAIL = "demo@gmail.com";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return UserMapper.toResponse(user);
    }

    @Transactional
    public UserResponse save(UserRequest dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());

        userRepository.save(user);
        return UserMapper.toResponse(user);
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        ensureDemoAccountIsReadOnly(user);
        if (isDemoAccountEmail(dto.getEmail())) {
            throw new DemoAccountReadOnlyException();
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        userRepository.save(user);
        return UserMapper.toResponse(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        ensureDemoAccountIsReadOnly(user);
        userRepository.delete(user);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        ensureDemoAccountIsReadOnly(user);

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidPasswordException();
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new SamePasswordException();
        }

        user.setPassword(passwordEncoder.encode(newPassword));
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        return UserMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        ensureDemoAccountIsReadOnly(user);
        if (isDemoAccountEmail(dto.getEmail())) {
            throw new DemoAccountReadOnlyException();
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        userRepository.save(user);

        return UserMapper.toResponse(user);
    }

    private void ensureDemoAccountIsReadOnly(User user) {
        if (isDemoAccountEmail(user.getEmail())) {
            throw new DemoAccountReadOnlyException();
        }
    }

    private boolean isDemoAccountEmail(String email) {
        return email != null && DEMO_ACCOUNT_EMAIL.equalsIgnoreCase(email.trim());
    }
}
