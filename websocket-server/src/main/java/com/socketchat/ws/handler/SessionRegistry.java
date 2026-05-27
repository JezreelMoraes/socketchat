package com.socketchat.ws.handler;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

/**
 * Mantém em memória o mapa de usuários conectados e em quais conversas estão.
 * Nenhum dado aqui é persistido — é estado efêmero de conexão.
 */
@Component
public class SessionRegistry {

    // userId -> WebSocketSession
    private final Map<UUID, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    // conversationId -> Set<userId>
    private final Map<UUID, Set<UUID>> conversationMembers = new ConcurrentHashMap<>();

    // sessionId -> userId (para lookup reverso no disconnect)
    private final Map<String, UUID> sessionToUser = new ConcurrentHashMap<>();

    public void register(UUID userId, WebSocketSession session) {
        userSessions.put(userId, session);
        sessionToUser.put(session.getId(), userId);
    }

    public void unregister(String sessionId) {
        UUID userId = sessionToUser.remove(sessionId);
        if (userId != null) {
            userSessions.remove(userId);
            conversationMembers.values().forEach(members -> members.remove(userId));
        }
    }

    public void joinConversation(UUID conversationId, UUID userId) {
        conversationMembers
            .computeIfAbsent(conversationId, k -> ConcurrentHashMap.newKeySet())
            .add(userId);
    }

    public void leaveConversation(UUID conversationId, UUID userId) {
        Set<UUID> members = conversationMembers.get(conversationId);
        if (members != null) members.remove(userId);
    }

    public Set<UUID> getMembersOf(UUID conversationId) {
        return conversationMembers.getOrDefault(conversationId, Set.of());
    }

    public Optional<WebSocketSession> getSession(UUID userId) {
        return Optional.ofNullable(userSessions.get(userId));
    }

    public Optional<UUID> getUserIdBySessionId(String sessionId) {
        return Optional.ofNullable(sessionToUser.get(sessionId));
    }
}
