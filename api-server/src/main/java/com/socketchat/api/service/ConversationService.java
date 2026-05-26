package com.socketchat.api.service;

import com.socketchat.api.dto.ConversationDto;
import com.socketchat.api.model.Conversation;
import com.socketchat.api.model.User;
import com.socketchat.api.repository.ConversationRepository;
import com.socketchat.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ConversationDto.Response> findAllForUser(UUID userId) {
        return conversationRepository.findAllByParticipantId(userId).stream()
            .map(ConversationDto.Response::from)
            .toList();
    }

    @Transactional
    public ConversationDto.Response getOrCreatePrivate(UUID requesterId, UUID targetId) {
        return conversationRepository
            .findPrivateConversation(requesterId, targetId)
            .map(ConversationDto.Response::from)
            .orElseGet(() -> {
                User requester = userRepository.findById(requesterId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
                User target = userRepository.findById(targetId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuário alvo não encontrado"));

                Conversation conversation = Conversation.builder()
                    .isGroup(false)
                    .participants(new HashSet<>(Set.of(requester, target)))
                    .build();

                return ConversationDto.Response.from(conversationRepository.save(conversation));
            });
    }

    @Transactional
    public ConversationDto.Response createGroup(UUID creatorId, ConversationDto.CreateGroupRequest request) {
        Set<User> participants = new HashSet<>(userRepository.findAllById(request.participantIds()));

        User creator = userRepository.findById(creatorId)
            .orElseThrow(() -> new IllegalArgumentException("Criador não encontrado"));
        participants.add(creator);

        Conversation conversation = Conversation.builder()
            .isGroup(true)
            .name(request.name())
            .participants(participants)
            .build();

        return ConversationDto.Response.from(conversationRepository.save(conversation));
    }

    @Transactional(readOnly = true)
    public boolean isParticipant(UUID conversationId, UUID userId) {
        return conversationRepository.findById(conversationId)
            .map(c -> c.getParticipants().stream().anyMatch(p -> p.getId().equals(userId)))
            .orElse(false);
    }
}
