package com.socketchat.api.service;

import com.socketchat.api.dto.MessageDto;
import com.socketchat.api.model.Conversation;
import com.socketchat.api.model.Message;
import com.socketchat.api.model.User;
import com.socketchat.api.repository.ConversationRepository;
import com.socketchat.api.repository.MessageRepository;
import com.socketchat.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    /**
     * Persiste uma mensagem. Chamado pelo websocket-server via HTTP
     * após receber e repassar a mensagem em tempo real.
     */
    @Transactional
    public MessageDto.Response save(MessageDto.SaveRequest request) {
        Conversation conversation = conversationRepository.findById(request.conversationId())
            .orElseThrow(() -> new IllegalArgumentException("Conversa não encontrada"));

        User sender = userRepository.findById(request.senderId())
            .orElseThrow(() -> new IllegalArgumentException("Remetente não encontrado"));

        boolean isParticipant = conversation.getParticipants().stream()
            .anyMatch(p -> p.getId().equals(sender.getId()));

        if (!isParticipant) {
            throw new IllegalArgumentException("Usuário não é participante dessa conversa");
        }

        Message message = Message.builder()
            .conversation(conversation)
            .sender(sender)
            .content(request.content())
            .build();

        return MessageDto.Response.from(messageRepository.save(message));
    }

    @Transactional(readOnly = true)
    public Page<MessageDto.Response> findByConversation(UUID conversationId, int page, int size) {
        return messageRepository
            .findByConversationIdOrderByCreatedAtDesc(conversationId, PageRequest.of(page, size))
            .map(MessageDto.Response::from);
    }
}
