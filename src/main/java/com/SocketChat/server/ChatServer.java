package com.SocketChat.server;

import java.net.InetSocketAddress;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import com.SocketChat.communs.Loggable;

public class ChatServer extends WebSocketServer implements Loggable {

    public ChatServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        logInfo("Conectou: " + conn.getRemoteSocketAddress());
        conn.send("Bem-vindo ao chat!");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        logInfo("Mensagem: " + message + " de: " + conn.getRemoteSocketAddress());
        broadcast(message);
        // broadcast para todos os conectados
//        Collection<WebSocket> clients = getConnections();
//        for (WebSocket client : clients) {
//            if (client.isOpen()) {
//                client.send(message);
//            }
//        }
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

    public static void main(String[] args) throws Exception {
        new ChatServer(8080).start();
    }

    @Override
    public String buildInfo() {
        return "[ChatServer]";
    }
}
