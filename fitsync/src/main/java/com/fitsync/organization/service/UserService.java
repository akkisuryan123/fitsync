package com.fitsync.organization.service;

import com.fitsync.organization.dto.UserRequestDto;
import com.fitsync.organization.dto.UserResponseDto;
import com.fitsync.organization.entity.User;
import com.fitsync.organization.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public UserResponseDto registerUser(UserRequestDto requestDto) {

        String email = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        String username = requestDto.getUsername();

        if (username != null && !username.isBlank()) {
            username = username.trim();

            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException(
                        "Username is already taken"
                );
            }
        } else {
            username = null;
        }

        User user = new User();

        user.setFullName(requestDto.getFullName().trim());
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(requestDto.getPassword())
        );
        user.setPhone(requestDto.getPhone());

        User savedUser = userRepository.save(user);
        return UserResponseDto.builder()
                .id(savedUser.getId())
                .fullName(savedUser.getFullName())
                .email(savedUser.getEmail())
                .username(savedUser.getUsername())
                .phone(savedUser.getPhone())
                .emailVerified(savedUser.isEmailVerified())
                .enabled(savedUser.isEnabled())
                .build();
    }
}
