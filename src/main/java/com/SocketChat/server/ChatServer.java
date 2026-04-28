package com.SocketChat.server;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import com.SocketChat.communs.GsonUtils;
import com.SocketChat.communs.Loggable;
import com.SocketChat.communs.SocketEvent;
import com.SocketChat.communs.SocketEventBuilder;

public class ChatServer extends WebSocketServer implements Loggable {

    private final Map<String, Set<WebSocket>> rooms = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        new ChatServer(8080).start();
    }

    public ChatServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket webSocket, ClientHandshake handshake) {
        String room = parseRoom(handshake.getResourceDescriptor());
        rooms.computeIfAbsent(room, k -> ConcurrentHashMap.newKeySet()).add(webSocket);
        webSocket.setAttachment(room);

        logInfo("Conectou na sala: " + room);
        InetSocketAddress inetSocketAddress = webSocket.getRemoteSocketAddress();
        logInfo("Conectou: " + inetSocketAddress);

        ClientData clientData = ClientData.from(webSocket.getRemoteSocketAddress());
        broadCastOtherClients(room, webSocket, SocketEventBuilder.newClientAnnounce(clientData));
    }

    @Override
    public void onMessage(WebSocket webSocket, String message) {
        String room = webSocket.getAttachment();

        SocketEvent socketEvent = GsonUtils.fromJson(message, SocketEvent.class);
        broadCastOtherClients(room, webSocket, socketEvent);
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        logInfo("Desconectou: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        logError(ex.toString());
    }

    @Override
    public void onStart() {
        logInfo("Rodando na porta " + getPort());
    }

    @Override
    public String buildInfo() {
        return "[ChatServer]";
    }

    private String parseRoom(String resource) {
        // ex: /chat/sala1 → "sala1"
        String[] parts = resource.split("/");
        return parts.length > 2 ? parts[2] : "geral";
    }

    private void broadCastOtherClients(String room, WebSocket webSocket, SocketEvent socketEvent) {
        Set<WebSocket> clients = rooms.getOrDefault(room, Set.of());
        for (WebSocket client : clients) {
            if (client != webSocket && client.isOpen()) {
                client.send(GsonUtils.toJson(socketEvent));
            }
        }
    }
}
