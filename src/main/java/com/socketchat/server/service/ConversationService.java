package com.socketchat.server.service;

import java.util.Optional;
import java.util.Set;

import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.User;

public class ConversationService extends BaseService {

    public static Conversation create(boolean isGroup, String name, Set<User> participants) {
        return withNewTransaction(entityManager -> {
            Conversation conversation = new Conversation(isGroup, name, participants);
            entityManager.persist(conversation);
            return conversation;
        });
    }

    public static Optional<Conversation> findById(Long id) {
        return query(entityManager -> {
            return Optional.of(entityManager.find(Conversation.class, id));
        });
    }
}
