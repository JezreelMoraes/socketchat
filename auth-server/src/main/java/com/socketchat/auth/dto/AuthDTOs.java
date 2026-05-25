package com.socketchat.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDTOs {

    private AuthDTOs() {}

    // ── Request ──────────────────────────────────────────────────────────────

    public record LoginRequest(
            @NotBlank(message = "Username é obrigatório")
            @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
            String username,

            @NotBlank(message = "Password é obrigatório")
            @Size(min = 6, message = "Password deve ter ao menos 6 caracteres")
            String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Username é obrigatório")
            @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
            String username,

            @NotBlank(message = "Password é obrigatório")
            @Size(min = 6, message = "Password deve ter ao menos 6 caracteres")
            String password
    ) {}

    // ── Response ─────────────────────────────────────────────────────────────

    public record AuthResponse(
            String accessToken,
            String tokenType,
            long expiresIn,   // segundos
            String username,
            String role
    ) {
        public static AuthResponse of(String token, long expiresIn, String username, String role) {
            return new AuthResponse(token, "Bearer", expiresIn, username, role);
        }
    }

    public record ErrorResponse(
            int status,
            String error,
            String message
    ) {}
}
