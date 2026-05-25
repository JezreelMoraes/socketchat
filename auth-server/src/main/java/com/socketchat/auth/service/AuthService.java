package com.socketchat.auth.service;

import com.socketchat.auth.dto.AuthDTOs.*;
import com.socketchat.auth.model.User;
import com.socketchat.auth.repository.UserRepository;
import com.socketchat.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    // ── Login ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Lança BadCredentialsException ou DisabledException automaticamente
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtService.generateToken(userDetails);
        String role = userDetails.getAuthorities().stream()
                .findFirst().map(a -> a.getAuthority()).orElse("ROLE_USER");

        log.info("Login bem-sucedido para o usuário: {}", request.username());
        return AuthResponse.of(token, jwtService.getExpirationSeconds(), request.username(), role);
    }

    // ── Registro ──────────────────────────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username já está em uso: " + request.username());
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(User.Role.ROLE_USER)
                .build();

        userRepository.save(user);
        log.info("Novo usuário registrado: {}", request.username());

        // Gera token imediatamente após o registro (UX: não precisa fazer login separado)
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.of(token, jwtService.getExpirationSeconds(), request.username(), user.getRole().name());
    }

    // ── Validação de token (usado pelo websocket-server) ──────────────────────

    public boolean validateToken(String token) {
        try {
            if (!jwtService.validateTokenStructure(token)) return false;
            String username = jwtService.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            return jwtService.isTokenValid(token, userDetails);
        } catch (Exception e) {
            log.warn("Validação de token falhou: {}", e.getMessage());
            return false;
        }
    }
}
