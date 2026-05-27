package com.socketchat.api.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.socketchat.api.dto.AuthDto;
import com.socketchat.api.dto.UserDto;
import com.socketchat.api.model.User;
import com.socketchat.api.repository.UserRepository;
import com.socketchat.api.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username já está em uso");
        }
        if (userRepository.existsByNumber(request.number())) {
            throw new IllegalArgumentException("E-mail já está em uso");
        }

        User user = User.builder()
            .username(request.username())
            .number(request.number())
            .passwordHash(passwordEncoder.encode(request.password()))
            .displayName(request.username())
            .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getId().toString(), user.getUsername());
        return new AuthDto.TokenResponse(token, UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthDto.TokenResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = jwtService.generateToken(user.getId().toString(), user.getUsername());
        return new AuthDto.TokenResponse(token, UserDto.from(user));
    }
}
