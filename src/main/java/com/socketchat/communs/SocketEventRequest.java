package com.socketchat.communs;

import org.java_websocket.WebSocket;

import com.google.gson.JsonObject;
import com.socketchat.communs.enums.SocketEventType;
import com.socketchat.server.Client;

public record SocketEventRequest(
    WebSocket socket,
    Client client,
    SocketEventType type,
    JsonObject data
) {
    public SocketEventRequest(WebSocket socket, RawSocketEventRequest request) {
        this(
            socket,
            socket.getAttachment(),
            request.type(),
            request.data()
        );
    }

    public boolean isFromLoggedClient() {
        return client != null;
    }
}
