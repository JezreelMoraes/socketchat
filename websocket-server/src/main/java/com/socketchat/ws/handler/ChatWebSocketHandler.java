package com.socketchat.ws.handler;

import java.io.IOException;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.socketchat.ws.client.ApiClient;
import com.socketchat.ws.model.IncomingMessage;
import com.socketchat.ws.model.MessageSaveRequest;
import com.socketchat.ws.model.MessageSaveResponse;
import com.socketchat.ws.model.OutgoingMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Handler principal do WebSocket.
 * <p>
 * Responsabilidades:
 * - Gerenciar sessões conectadas (via SessionRegistry)
 * - Distribuir mensagens em tempo real para os membros da conversa
 * - Delegar persistência e validações ao api-server via ApiClient
 * <p>
 * O que NÃO faz:
 * - Acesso a banco de dados
 * - Lógica de autenticação (JWT validado no handshake)
 * - Regras de negócio sobre usuários/conversas
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final SessionRegistry sessionRegistry;
    private final ApiClient apiClient;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        UUID userId = extractUserId(session);
        if (userId == null) {
            closeUnauthorized(session);
            return;
        }
        sessionRegistry.register(userId, session);
        log.info("Usuário {} conectado (session={})", userId, session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        UUID senderId = extractUserId(session);
        if (senderId == null) return;

        IncomingMessage incoming = objectMapper.readValue(message.getPayload(), IncomingMessage.class);

        // 1. Valida se o remetente pode enviar para essa conversa
        if (!apiClient.isParticipant(incoming.conversationId(), senderId)) {
            sendError(session, "Você não é participante dessa conversa");
            return;
        }

        // 2. Persiste a mensagem no api-server (async idealmente, mas aqui síncrono por simplicidade)
        MessageSaveRequest saveRequest = new MessageSaveRequest(
            incoming.conversationId(),
            senderId,
            incoming.content()
        );
        MessageSaveResponse saved = apiClient.saveMessage(saveRequest);
        if (saved == null) {
            sendError(session, "Erro ao processar mensagem");
            return;
        }

        // 3. Distribui em tempo real para todos na conversa
        OutgoingMessage outgoing = OutgoingMessage.message(saved);
        broadcast(incoming.conversationId(), outgoing);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UUID userId = sessionRegistry.getUserIdBySessionId(session.getId()).orElse(null);
        sessionRegistry.unregister(session.getId());
        log.info("Sessão {} encerrada (userId={}, status={})", session.getId(), userId, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Erro de transporte na sessão {}: {}", session.getId(), exception.getMessage());
        sessionRegistry.unregister(session.getId());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void broadcast(UUID conversationId, OutgoingMessage message) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("Erro ao serializar mensagem: {}", e.getMessage());
            return;
        }

        sessionRegistry.getMembersOf(conversationId).forEach(memberId ->
            sessionRegistry.getSession(memberId).ifPresent(memberSession -> {
                if (memberSession.isOpen()) {
                    try {
                        memberSession.sendMessage(new TextMessage(payload));
                    } catch (IOException e) {
                        log.warn("Falha ao entregar mensagem para {}: {}", memberId, e.getMessage());
                    }
                }
            })
        );
    }

    private void sendError(WebSocketSession session, String error) throws IOException {
        session.sendMessage(new TextMessage(
            objectMapper.writeValueAsString(java.util.Map.of("event", "ERROR", "message", error))
        ));
    }

    private UUID extractUserId(WebSocketSession session) {
        // userId injetado no handshake pelo JwtHandshakeInterceptor
        Object userId = session.getAttributes().get("userId");
        if (userId instanceof UUID) return (UUID) userId;
        if (userId instanceof String) return UUID.fromString((String) userId);
        return null;
    }

    private void closeUnauthorized(WebSocketSession session) {
        try {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Não autenticado"));
        } catch (IOException ignored) {}
    }
}
