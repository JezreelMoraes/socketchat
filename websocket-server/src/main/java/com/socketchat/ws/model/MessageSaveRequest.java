package com.socketchat.ws.model;

import java.util.UUID;

public record MessageSaveRequest(
    UUID conversationId,
    UUID senderId,
    String content
) {}
