package com.socketchat.server.service;

import java.util.List;

import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.ConversationParticipant;
import com.socketchat.server.model.User;

public class ConversationParticipantService extends BaseService {

    public static void addParticipant(Conversation conversation, User user, boolean admin) {
        withNewTransaction(entityManager -> {
            ConversationParticipant conversationParticipant = new ConversationParticipant(
                entityManager.merge(conversation),
                entityManager.merge(user),
                admin
            );

            entityManager.persist(conversationParticipant);
            return null;
        });
    }

    public static List<ConversationParticipant> findByConversation(Long conversationId) {
        return query(entityManager -> {
                return entityManager.createQuery(
                    "FROM ConversationParticipant cp WHERE cp.conversation.id = :id",
                    ConversationParticipant.class
                )
                    .setParameter("id", conversationId)
                    .getResultList();
            }
        );
    }
}
