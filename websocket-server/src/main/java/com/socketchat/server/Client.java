package com.socketchat.server;

import org.java_websocket.WebSocket;

import com.socketchat.server.model.User;

public record Client(
    WebSocket socket,
    User user
) {
    public static Client create(WebSocket socket, User user) {
        return new Client(socket, user);
    }

    public Long id() {
        return user.getId();
    }

    public String username() {
        return user.getUsername();
    }

    public String number() {
        return user.getNumber().getValue();
    }
}
