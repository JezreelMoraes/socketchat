package com.socketchat.server.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.socketchat.communs.EventContext;
import com.socketchat.communs.SocketEventBuilder;
import com.socketchat.communs.enums.MessageDirection;
import com.socketchat.communs.enums.MessageStatus;
import com.socketchat.communs.enums.MessageType;
import com.socketchat.server.ChatServer;
import com.socketchat.server.Client;
import com.socketchat.server.MessageEvent;
import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.FileContent;
import com.socketchat.server.model.Message;
import com.socketchat.server.model.User;

import jakarta.persistence.EntityManager;

public class MessageService extends BaseService {

    private final ChatServer server;

    public MessageService(ChatServer server) {
        this.server = server;
    }

    public void handleMessageEvent(EventContext<MessageEvent> context) {
        Client client = context.client();
        MessageEvent messageEvent = context.data();

        if (!isValidMessageEvent(messageEvent)) return;

        saveMessage(client, messageEvent);
        processSendMessageIfNecessary(client, messageEvent);
    }

    private boolean isValidMessageEvent(MessageEvent messageEvent) {
        if (messageEvent.toNumber() == null || messageEvent.toNumber().isEmpty()) {
            logInfo("Ignorando mensagem sem destinatário");
            return false;
        }

        if (messageEvent.content() == null || messageEvent.content().isEmpty()) {
            logInfo("Ignorando mensagem vazia");
            return false;
        }

        User toUser = UserService.findByNumber(messageEvent.toNumber()).orElse(null);
        if (toUser == null) {
            logInfo("Nenhum User encontrado para número: [" + messageEvent.toNumber() + "]");
            return false;
        }

        return true;
    }

    private void saveMessage(Client client, MessageEvent messageEvent) {
        User toUser = UserService.findByNumber(messageEvent.toNumber()).orElse(new User());

        save(
            ConversationService.findOrCreatePrivate(client.user(), toUser),
            client.user(),
            null,
            messageEvent.content(),
            MessageType.SEND_MESSAGE
        );
    }

    private void processSendMessageIfNecessary(Client client, MessageEvent messageEvent) {
        if (!shouldSendMessage(client, messageEvent)) return;

        Client toClient = server.findClientByNumber(messageEvent.toNumber()).orElse(null);
        if (toClient == null) {
            logInfo("Cliente [" + messageEvent.toNumber() + " ] não está online");
            return;
        }

        MessageEvent toMessageEvent = new MessageEvent(
            toClient.number(),
            client.number(),
            messageEvent.content(),
            MessageDirection.RECEIVED,
            LocalDateTime.now(),
            false
        );

        sendMessage(toClient, toMessageEvent);
    }

    public void sendMessage(Client client, MessageEvent messageEvent) {
        server.sendEvent(client, SocketEventBuilder.message(messageEvent));
    }

    private boolean shouldSendMessage(Client client, MessageEvent messageEvent) {
        if (client.number().equalsIgnoreCase(messageEvent.toNumber())) {
            logInfo("Ignorando mensagem para si mesmo");
            return false;
        }

        return true;
    }

    public static Message save(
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

    public static List<Message> listByConversation(Long conversationId) {
        return query(entityManager -> {
            return entityManager.createQuery(
                "FROM Message m WHERE m.conversation.id = :id ORDER BY m.dateCreated ASC",
                Message.class
            )   .setParameter("id", conversationId)
                .getResultList();
        });
    }

    public static List<MessageEvent> listEventsByConversation(Long conversationId, User me) {
        return query(em -> {
            List<Message> messages = em.createQuery(
                    "FROM Message m WHERE m.conversation.id = :id ORDER BY m.dateCreated ASC",
                    Message.class
                )
                .setParameter("id", conversationId)
                .getResultList();

            return messages.stream()
                .map(m -> toEvent(em, m, me))
                .toList();
        });
    }

    public static Optional<User> findRecipient(Message message) {
        return query(em ->
            em.createQuery("""
            SELECT cp.user FROM ConversationParticipant cp
            WHERE cp.conversation.id = :cid
              AND cp.user.id <> :senderId
        """, User.class)
                .setParameter("cid", message.getConversation().getId())
                .setParameter("senderId", message.getSender().getId())
                .getResultStream()
                .findFirst()
        );
    }

    public static MessageEvent toEvent(EntityManager em, Message message, User me) {
        boolean isMeSender = message.getSender().getId().equals(me.getId());

        User other;

        if (isMeSender) {
            other = em.createQuery("""
            SELECT cp.user FROM ConversationParticipant cp
            WHERE cp.conversation.id = :cid
              AND cp.user.id <> :meId
        """, User.class)
            .setParameter("cid", message.getConversation().getId())
            .setParameter("meId", me.getId())
            .getResultStream()
            .findFirst()
            .orElse(me);
        } else {
            other = message.getSender();
        }

        return new MessageEvent(
            other.getNumber().getValue(),
            me.getNumber().getValue(),
            message.getContent(),
            isMeSender ? MessageDirection.SENT : MessageDirection.RECEIVED,
            message.getDateCreated(),
            message.getMessageTypeStatus() == MessageStatus.READ_MESSAGE
        );
    }

    @Override
    public String buildInfo() {
        return "[MessageService]";
    }

}
