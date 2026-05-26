package com.socketchat.ws.model;

import java.time.Instant;
import java.util.UUID;

public record OutgoingMessage(
    String event,        // "MESSAGE", "USER_JOINED", "USER_LEFT"
    UUID conversationId,
    UUID messageId,
    UUID senderId,
    String senderUsername,
    String content,
    Instant timestamp
) {
    public static OutgoingMessage message(MessageSaveResponse saved) {
        return new OutgoingMessage(
            "MESSAGE",
            saved.conversationId(),
            saved.id(),
            saved.senderId(),
            saved.senderUsername(),
            saved.content(),
            saved.createdAt()
        );
    }

    public static OutgoingMessage userJoined(UUID conversationId, UUID userId, String username) {
        return new OutgoingMessage("USER_JOINED", conversationId, null, userId, username, null, Instant.now());
    }

    public static OutgoingMessage userLeft(UUID conversationId, UUID userId, String username) {
        return new OutgoingMessage("USER_LEFT", conversationId, null, userId, username, null, Instant.now());
    }
}
