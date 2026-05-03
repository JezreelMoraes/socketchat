package com.socketchat.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.java_websocket.WebSocket;

import com.socketchat.server.model.User;

public record Client(
    WebSocket socket,
    User user,
    Long id,
    String name,
    String number,
    Map<String, Client> network
) {
    public static Client create(WebSocket socket, User user) {
        return new Client(
            socket,
            user,
            user.getId(),
            user.getName(),
            user.getNumber().getValue(),
            new ConcurrentHashMap<>()
        );
    }
}
