package com.socketchat.ws.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.Key;
import java.util.List;
import java.util.Map;

/**
 * Intercepta o handshake WebSocket para validar o JWT.
 * O token é passado como query param: ws://host/ws/chat?token=...
 * (Headers não funcionam bem em WebSocket no browser)
 */
@Slf4j
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final Key signingKey;

    public JwtHandshakeInterceptor(@Value("${jwt.secret}") String secret) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler handler, Map<String, Object> attributes) {
        List<String> tokens = UriComponentsBuilder.fromUri(request.getURI())
            .build()
            .getQueryParams()
            .get("token");

        if (tokens == null || tokens.isEmpty()) {
            log.warn("Tentativa de conexão WebSocket sem token");
            return false;
        }

        try {
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(tokens.get(0))
                .getBody();

            attributes.put("userId", claims.getSubject());
            attributes.put("username", claims.get("username", String.class));
            return true;

        } catch (JwtException e) {
            log.warn("Token WebSocket inválido: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler handler, Exception exception) {}
}
