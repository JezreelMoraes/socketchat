package com.socketchat.communs;

import org.java_websocket.WebSocket;

import com.socketchat.server.Client;

public record EventContext <T extends EventData> (
    WebSocket socket,
    Client client,
    T data
) {
    public static <T extends EventData> EventContext<T> build(WebSocket socket, T data) {
        return new EventContext<>(
            socket, socket.getAttachment(), data
        );
    }
}
