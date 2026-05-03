package com.socketchat.server;

import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.function.Consumer;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import com.socketchat.communs.GsonUtils;
import com.socketchat.communs.Loggable;
import com.socketchat.communs.SocketEvent;
import com.socketchat.communs.SocketEventBuilder;
import com.socketchat.server.model.User;
import com.socketchat.server.service.UserService;

public class ChatServer extends WebSocketServer implements Loggable {

    public static void main(String[] args) throws Exception {
        DatabaseUtils.init();
        new ChatServer(8080).start();
    }

    public ChatServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket socket, ClientHandshake handshake) {
        logInfo("Conectou: " + socket.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket socket, String message) {
        logInfo("Recebendo: " + message);

        SocketEvent event = GsonUtils.fromJson(message, SocketEvent.class);
        event.setSocket(socket);

        processEvent(event);
    }

    @Override
    public void onClose(WebSocket socket, int code, String reason, boolean remote) {
        logInfo("Desconectou: " + socket.getRemoteSocketAddress());

        Client client = socket.getAttachment();
        if (client == null) return;

        announceClientOff(socket.getAttachment());
    }

    @Override
    public void onError(WebSocket socket, Exception ex) {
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

    private void processEvent(SocketEvent event)  {
        if (!shouldProcessEvent(event)) {
            logInfo("Ignorando cliente não logado");
            return;
        }

        switch (event.getType()) {
            case LOGIN -> doLogin(event);
            case MESSAGE -> sendMessage(event);
            case FILE -> sendFile(event);
            default -> logInfo("Ignorando evento: " + event.getType());
        }
    }

    private void sendMessage(SocketEvent event) {
        String toClientName = event.getData(SocketEvent.DataType.TO);
        if (toClientName == null || toClientName.isEmpty()) {
            logInfo("Ignorando mensagem sem destino");
            return;
        }

        Client client = event.getSocket().getAttachment();
        if (client.name().equalsIgnoreCase(toClientName)) {
            logInfo("Ignorando mensagem para si mesmo");
            return;
        }

        addClientNetworkIfNecessary(client, toClientName);

        Client toClient = client.network().getOrDefault(toClientName, null);
        if (toClient == null) {
            logInfo("Cliente " + toClientName + " não encontrado");
            return;
        }

        if (toClient.socket().isClosed()) {
            logInfo("toClient deslogado");
            client.network().remove(toClientName);
            return;
        }

        String message = event.getData(SocketEvent.DataType.CONTENT);
        sendEvent(toClient, SocketEventBuilder.message(client.number(), message));
    }

    private void sendFile(SocketEvent event) {
        logInfo("Enviando arquivo...");
    }

    private void doLogin(SocketEvent event) {
        WebSocket socket = event.getSocket();
        String jsonUserLogin = event.getData(SocketEvent.DataType.CONTENT);
        UserLogin userLogin = GsonUtils.fromJson(jsonUserLogin, UserLogin.class);

        User user = UserService.findByNumber(userLogin.number())
            .orElseGet(() -> UserService.create(userLogin));

        Client client = Client.create(socket, user);
        socket.setAttachment(client);

        announceClientOn(client);
    }

    private void announceClientOn(Client client) {
        forEachOtherClient(client, c -> {
            sendEvent(c, SocketEventBuilder.clientOn(UserLogin.fromUser(client.user())));
        });

        UserService.findAll()
            .stream()
            .filter(u -> !u.getId().equals(client.id()))
            .forEach(u -> {
                if (findClientById(u.getId()).isPresent()) {
                    sendEvent(client, SocketEventBuilder.clientOn(UserLogin.fromUser(u)));
                } else {
                    sendEvent(client, SocketEventBuilder.clientOff(UserLogin.fromUser(u)));
                }
            });
    }

    private void announceClientOff(Client client) {
        forEachOtherClient(client, c -> {
            sendEvent(c, SocketEventBuilder.clientOff(UserLogin.fromUser(client.user())));
        });
    }

    private void forEachOtherClient(Client client, Consumer<Client> action) {
        getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(c -> !c.equals(client))
            .forEach(action);
    }

    private boolean shouldProcessEvent(SocketEvent event) {
        if (isLoggedIn(event.getSocket())) return true;
        return event.getType().equals(SocketEvent.Type.LOGIN);
    }

    private boolean isLoggedIn(WebSocket socket) {
        return socket.getAttachment() != null;
    }

    private Optional<Client> findClientByName(String name) {
        return getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.name().equalsIgnoreCase(name))
            .findFirst();
    }

    private Optional<Client> findClientById(Long id) {
        return getConnections()
            .stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.id().equals(id))
            .findFirst();
    }

    private void addClientNetworkIfNecessary(Client client, String name) {
        client.network().computeIfAbsent(name, k -> findClientByName(k).orElse(null));
    }

    private void sendEvent(Client client, SocketEvent event) {
        if (client.socket().isClosed()) {
            logInfo("Cliente deslogado, ignorando envio de evento");
            return;
        }

        String content = GsonUtils.toJson(event);
        logInfo("Enviando: " + content);
        client.socket().send(content);
    }

}
