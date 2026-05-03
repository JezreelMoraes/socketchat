package com.socketchat.server.service;

import java.util.List;

import com.socketchat.communs.enums.MessageStatus;
import com.socketchat.communs.enums.MessageType;
import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.FileContent;
import com.socketchat.server.model.Message;
import com.socketchat.server.model.User;

public class MessageService extends BaseService {

    public static Message send(
        Conversation conversation,
        User sender,
        FileContent file,
        String content,
        MessageType type
    ) {
        return withNewTransaction(entityManager -> {
            Message message = new Message(
                entityManager.merge(conversation),
                entityManager.merge(sender),
                content,
                file != null ? entityManager.merge(file) : null,
                type,
                MessageStatus.SENT
            );

            entityManager.persist(message);
            return message;
        });
    }

    public static List<Message> getByConversation(Long conversationId) {
        return query(entityManager -> {
                return entityManager.createQuery(
                    "FROM Message m WHERE m.conversation.id = :id ORDER BY m.dateCreated ASC",
                    Message.class
                )   .setParameter("id", conversationId)
                    .getResultList();
            }
        );
    }
}
