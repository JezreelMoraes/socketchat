package com.socketchat.api.dto;

import com.socketchat.api.model.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class MessageDto {

    public record Response(
        UUID id,
        UUID conversationId,
        UserDto sender,
        String content,
        Instant createdAt
    ) {
        public static Response from(Message m) {
            return new Response(
                m.getId(),
                m.getConversation().getId(),
                UserDto.from(m.getSender()),
                m.getContent(),
                m.getCreatedAt()
            );
        }
    }

    // Usado pelo websocket-server para persistir mensagens via HTTP
    public record SaveRequest(
        @NotNull UUID conversationId,
        @NotNull UUID senderId,
        @NotBlank String content
    ) {}
}
