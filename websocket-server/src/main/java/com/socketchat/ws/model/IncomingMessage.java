package com.socketchat.ws.model;

import java.util.UUID;

public record IncomingMessage(
    UUID conversationId,
    String content
) {}
