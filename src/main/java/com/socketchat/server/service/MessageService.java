package com.socketchat.server.service;

import java.util.Date;
import java.util.List;

import com.socketchat.communs.EventContext;
import com.socketchat.communs.SocketEventBuilder;
import com.socketchat.communs.enums.MessageStatus;
import com.socketchat.communs.enums.MessageType;
import com.socketchat.server.ChatServer;
import com.socketchat.server.Client;
import com.socketchat.server.MessageEvent;
import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.FileContent;
import com.socketchat.server.model.Message;
import com.socketchat.server.model.User;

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
            MessageType.MESSAGE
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
            new Date(),
            false
        );

        server.sendEvent(toClient, SocketEventBuilder.message(toMessageEvent));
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

    public static List<Message> getByConversation(Long conversationId) {
        return query(entityManager -> {
            return entityManager.createQuery(
                "FROM Message m WHERE m.conversation.id = :id ORDER BY m.dateCreated ASC",
                Message.class
            )   .setParameter("id", conversationId)
                .getResultList();
        });
    }

    @Override
    public String buildInfo() {
        return "[MessageService]";
    }

}
