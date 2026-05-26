package com.socketchat.api.dto;

import com.socketchat.api.model.Conversation;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ConversationDto {

    public record Response(
        UUID id,
        boolean isGroup,
        String name,
        Set<UserDto> participants
    ) {
        public static Response from(Conversation c) {
            return new Response(
                c.getId(),
                c.isGroup(),
                c.getName(),
                c.getParticipants().stream().map(UserDto::from).collect(Collectors.toSet())
            );
        }
    }

    public record CreateGroupRequest(
        @NotEmpty String name,
        @NotEmpty List<UUID> participantIds
    ) {}

    // Para iniciar conversa privada
    public record CreatePrivateRequest(
        UUID targetUserId
    ) {}
}
