package com.socketchat.auth.controller;

import com.socketchat.auth.dto.AuthDTOs.*;
import com.socketchat.auth.security.JwtService;
import com.socketchat.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    /**
     * POST /auth/login
     * Body: { "username": "...", "password": "..." }
     * Retorna o JWT para uso no websocket e nas demais requisições.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * POST /auth/register
     * Cria o usuário e retorna o JWT imediatamente (sem precisar de login separado).
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /auth/validate
     * Usado pelo websocket-server para verificar se o token é válido antes de aceitar a conexão.
     * Header: Authorization: Bearer <token>
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "reason", "Header ausente ou malformado"));
        }

        String token = authHeader.substring(7);
        boolean valid = authService.validateToken(token);

        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false));
        }

        String username = jwtService.extractUsername(token);
        String role = jwtService.extractRole(token);

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "username", username,
                "role", role
        ));
    }
}
