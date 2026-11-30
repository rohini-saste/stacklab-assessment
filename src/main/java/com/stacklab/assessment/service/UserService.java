package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.request.CreateUserRequest;
import com.stacklab.assessment.dto.request.UpdateUserRequest;
import com.stacklab.assessment.dto.response.PagedResponse;
import com.stacklab.assessment.dto.response.UserResponse;
import com.stacklab.assessment.exception.ConflictException;
import com.stacklab.assessment.exception.ResourceNotFoundException;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already in use: " + request.email());
        }
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(request.role())
                .isActive(true)
                .build();
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listUsers(Pageable pageable) {
        return PagedResponse.of(userRepository.findAll(pageable).map(userMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID uuid) {
        return userMapper.toResponse(findByUuid(uuid));
    }

    @Transactional
    public UserResponse updateUser(UUID uuid, UpdateUserRequest request) {
        User user = findByUuid(uuid);
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new ConflictException("Email already in use: " + request.email());
            }
            user.setEmail(request.email());
        }
        if (request.fullName() != null) user.setFullName(request.fullName());
        if (request.role() != null) user.setRole(request.role());
        if (request.isActive() != null) user.setActive(request.isActive());
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void deactivateUser(UUID uuid) {
        User user = findByUuid(uuid);
        user.setActive(false);
        userRepository.save(user);
    }

    private User findByUuid(UUID uuid) {
        return userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + uuid));
    }
}
