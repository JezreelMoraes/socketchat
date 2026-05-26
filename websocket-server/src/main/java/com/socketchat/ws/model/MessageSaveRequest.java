package com.socketchat.ws.model;

import java.util.UUID;

// DTO espelhado do api-server para a chamada HTTP
public record MessageSaveRequest(
    UUID conversationId,
    UUID senderId,
    String content
) {}
