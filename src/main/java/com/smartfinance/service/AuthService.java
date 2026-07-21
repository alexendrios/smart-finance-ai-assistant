package com.smartfinance.service;

import com.smartfinance.dto.AuthDtos.AuthResponse;
import com.smartfinance.dto.AuthDtos.LoginRequest;
import com.smartfinance.dto.AuthDtos.RegisterRequest;
import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.User;
import com.smartfinance.exception.EmailAlreadyInUseException;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyInUseException(request.email());
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved, JwtService.claimsWithUserId(saved.getId()));

        auditService.record(AuditAction.REGISTER, saved.getId(), saved.getEmail(), "Novo usuário cadastrado");

        return AuthResponse.of(token, jwtService.getExpirationMs(), saved.getId(), saved.getName(), saved.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado"));

        String token = jwtService.generateToken(user, JwtService.claimsWithUserId(user.getId()));

        auditService.record(AuditAction.LOGIN, user.getId(), user.getEmail(), "Login efetuado");

        return AuthResponse.of(token, jwtService.getExpirationMs(), user.getId(), user.getName(), user.getEmail());
    }
}
