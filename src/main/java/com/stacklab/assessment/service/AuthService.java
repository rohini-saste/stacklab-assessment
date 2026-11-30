package com.stacklab.assessment.service;

import com.stacklab.assessment.dto.request.LoginRequest;
import com.stacklab.assessment.dto.request.RegisterRequest;
import com.stacklab.assessment.dto.response.AuthResponse;
import com.stacklab.assessment.dto.response.UserResponse;
import com.stacklab.assessment.exception.ConflictException;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.repository.UserRepository;
import com.stacklab.assessment.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered: " + request.email());
        }
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(Role.EMPLOYEE)   // self-registration always creates EMPLOYEE
                .isActive(true)
                .build();
        userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getEmail());
        return new AuthResponse(token, userMapper.toResponse(user));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        String token = jwtTokenProvider.generateToken(auth);
        User user = userRepository.findByEmail(request.email()).orElseThrow();
        return new AuthResponse(token, userMapper.toResponse(user));
    }
}
