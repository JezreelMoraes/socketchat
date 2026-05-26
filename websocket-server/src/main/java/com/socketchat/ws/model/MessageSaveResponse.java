package com.socketchat.ws.model;

import java.time.Instant;
import java.util.UUID;

public record MessageSaveResponse(
    UUID id,
    UUID conversationId,
    UUID senderId,
    String senderUsername,
    String content,
    Instant createdAt
) {}
