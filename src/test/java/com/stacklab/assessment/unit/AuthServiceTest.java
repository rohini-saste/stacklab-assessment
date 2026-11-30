package com.stacklab.assessment.unit;

import com.stacklab.assessment.exception.ConflictException;
import com.stacklab.assessment.model.entity.User;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.repository.UserRepository;
import com.stacklab.assessment.service.AuthService;
import com.stacklab.assessment.service.UserMapper;
import com.stacklab.assessment.dto.request.RegisterRequest;
import com.stacklab.assessment.dto.response.AuthResponse;
import com.stacklab.assessment.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtTokenProvider jwtTokenProvider;
    @Mock UserMapper userMapper;

    @InjectMocks AuthService authService;

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest("alice@example.com", "Password1!", "Alice");
        when(userRepository.existsByEmail(req.email())).thenReturn(false);
        when(passwordEncoder.encode(req.password())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtTokenProvider.generateToken(anyString())).thenReturn("jwt-token");
        when(userMapper.toResponse(any())).thenReturn(null);

        AuthResponse resp = authService.register(req);

        assertThat(resp.token()).isEqualTo("jwt-token");
        verify(userRepository).save(argThat(u -> u.getRole() == Role.EMPLOYEE));
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest("dup@example.com", "Password1!", "Dup");
        when(userRepository.existsByEmail(req.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("dup@example.com");
    }
}
