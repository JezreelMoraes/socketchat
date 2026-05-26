package com.socketchat.ws.model;

import java.time.Instant;
import java.util.UUID;

// Payload que o cliente envia via WebSocket
public record IncomingMessage(
    UUID conversationId,
    String content
) {}
