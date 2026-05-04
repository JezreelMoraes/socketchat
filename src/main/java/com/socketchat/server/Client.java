package com.socketchat.server;

import org.java_websocket.WebSocket;

import com.socketchat.server.model.User;

public record Client(
    WebSocket socket,
    User user,
    Long id,
    String name,
    String number
) {
    public static Client create(WebSocket socket, User user) {
        return new Client(
            socket,
            user,
            user.getId(),
            user.getName(),
            user.getNumber().getValue()
        );
    }
}
