package com.socketchat.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.java_websocket.WebSocket;

public record Client(
    WebSocket socket,
    String name,
    Map<String, Client> network
) {
    public static Client create(WebSocket socket, String name) {
        return new Client(socket, name, new ConcurrentHashMap<>());
    }
}
