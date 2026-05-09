package com.socketchat.server.service;

import java.util.List;
import java.util.Optional;

import org.java_websocket.WebSocket;

import com.socketchat.communs.EventContext;
import com.socketchat.communs.PhoneNumber;
import com.socketchat.communs.SocketEventBuilder;
import com.socketchat.server.ChatServer;
import com.socketchat.server.Client;
import com.socketchat.server.UserLoginEvent;
import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.User;

public class UserService extends BaseService {

    private final ChatServer server;

    public UserService(ChatServer server) {
        this.server = server;
    }

    public void doLogin(EventContext<UserLoginEvent> context) {
        WebSocket socket = context.socket();
        UserLoginEvent data = context.data();

        User user = findByNumber(data.number()).orElseGet(() -> create(data));

        Client client = Client.create(socket, user);
        socket.setAttachment(client);

        announceClientOn(client);
    }

    public void announceClientOn(Client client) {
        server.forEachOtherClient(client, otherClient -> {
            server.sendEvent(otherClient, SocketEventBuilder.clientOn(client.user()));
        });

        sendUserConversation(client, client.user());

        findAll().stream()
            .filter(user -> !user.getId().equals(client.id()))
            .forEach(otherUser -> {
                sendUserOnlineStatus(client, otherUser);
                sendUserConversation(client, otherUser);
            });
    }

    public void announceClientOff(Client client) {
        server.forEachOtherClient(client, c -> {
            server.sendEvent(c, SocketEventBuilder.clientOff(client.user()));
        });
    }

    public void sendUserOnlineStatus(Client client, User user) {
        if (server.findClientById(user.getId()).isPresent()) {
            server.sendEvent(client, SocketEventBuilder.clientOn(user));
        } else {
            server.sendEvent(client, SocketEventBuilder.clientOff(user));
        }
    }

    public void sendUserConversation(Client client, User otherUser) {
        Conversation conversation = ConversationService.findPrivate(client.id(), otherUser.getId())
            .orElse(null);

        if (conversation == null) return;

        MessageService.listEventsByConversation(conversation.getId(), client.user()).forEach((messageEvent -> {
            server.getMessageService().sendMessage(client, messageEvent);
        }));
    }

    public static User create(UserLoginEvent userLoginEvent) {
        return withNewTransaction(entityManager -> {
            User user = new User(userLoginEvent.username(), new PhoneNumber(userLoginEvent.number()), null);
            entityManager.persist(user);
            return user;
        });
    }

    public static User create(String username, String number, String avatar) {
        return withNewTransaction(entityManager -> {
            User user = new User(username, new PhoneNumber(number), avatar);
            entityManager.persist(user);
            return user;
        });
    }

    public static Optional<User> findById(Long id) {
        return query(entityManager -> {
            return Optional.of(entityManager.find(User.class, id));
        });
    }

    public static Optional<User> findByNumber(String number) {
        return query(entityManager -> {
            return entityManager.createQuery(
                    "SELECT u FROM User u WHERE u.number = :number",
                    User.class
                )
                .setParameter("number", new PhoneNumber(number))
                .getResultStream()
                .findFirst();
        });
    }

    public static List<User> findAll() {
        return query(entityManager -> {
            return entityManager.createQuery("FROM User", User.class).getResultList();
        });
    }

    @Override
    public String buildInfo() {
        return "[UserService]";
    }
}
