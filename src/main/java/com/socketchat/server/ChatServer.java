package com.socketchat.server;

import java.net.InetSocketAddress;
import java.util.Date;
import java.util.Optional;
import java.util.function.Consumer;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import com.socketchat.communs.EventContext;
import com.socketchat.communs.EventData;
import com.socketchat.communs.SocketEventRequest;
import com.socketchat.communs.GsonUtils;
import com.socketchat.communs.Loggable;
import com.socketchat.communs.RawSocketEventRequest;
import com.socketchat.communs.SocketEventResponse;
import com.socketchat.communs.SocketEventBuilder;
import com.socketchat.communs.enums.SocketEventType;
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
        logInfo("Connecting: " + socket.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket socket, String message) {
        logInfo("Receiving: " + message);

        RawSocketEventRequest event = GsonUtils.fromJson(message, RawSocketEventRequest.class);
        handleRequest(SocketEventRequest.build(socket, event));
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

    private void handleRequest(SocketEventRequest request) {
        if (!shouldProcessRequest(request)) {
            logInfo("Ignorando cliente não logado");
            return;
        }

        switch (request.type()) {
            case LOGIN -> handle(request, UserLoginEvent.class, this::doLogin);
            case MESSAGE -> handle(request, MessageEvent.class, this::sendMessage);
            case FILE -> handle(request, FileEvent.class, this::sendFile);
            default -> logInfo("Ignorando evento: " + request.type());
        }
    }

    private <T extends EventData> void handle(
        SocketEventRequest request,
        Class<T> clazz,
        Consumer<EventContext<T>> handler
    ) {
        T data = GsonUtils.fromJson(request.data(), clazz);
        handler.accept(EventContext.build(request.socket(), data));
    }

    private void sendMessage(EventContext<MessageEvent> context) {
        Client client = context.client();
        MessageEvent event = context.data();

        if (event.toNumber() == null || event.toNumber().isEmpty()) {
            logInfo("Ignorando mensagem sem destino");
            return;
        }

        if (client.number().equalsIgnoreCase(event.toNumber())) {
            logInfo("Ignorando mensagem para si mesmo");
            return;
        }

        Client toClient = findClientByNumber(event.toNumber()).orElse(null);
        if (toClient == null) {
            logInfo("Cliente [" + event.toNumber() + "] não encontrado");
            return;
        }

        MessageEvent toEvent = new MessageEvent(
            toClient.number(),
            client.number(),
            event.content(),
            new Date(),
            false
        );

        sendEvent(toClient, SocketEventBuilder.message(toEvent));
    }

    private void sendFile(EventContext<FileEvent> eventContext) {
        logInfo("Enviando arquivo...");
    }

    private void doLogin(EventContext<UserLoginEvent> context) {
        WebSocket socket = context.socket();
        UserLoginEvent data = context.data();

        User user = UserService.findByNumber(data.number())
            .orElseGet(() -> UserService.create(data));

        Client client = Client.create(socket, user);
        socket.setAttachment(client);

        announceClientOn(client);
    }

    private void announceClientOn(Client client) {
        forEachOtherClient(client, c -> {
            sendEvent(c, SocketEventBuilder.clientOn(client.user()));
        });

        UserService.findAll()
            .stream()
            .filter(u -> !u.getId().equals(client.id()))
            .forEach(u -> {
                if (findClientById(u.getId()).isPresent()) {
                    sendEvent(client, SocketEventBuilder.clientOn(u));
                } else {
                    sendEvent(client, SocketEventBuilder.clientOff(u));
                }
            });
    }

    private void announceClientOff(Client client) {
        forEachOtherClient(client, c -> {
            sendEvent(c, SocketEventBuilder.clientOff(client.user()));
        });
    }

    private void forEachOtherClient(Client client, Consumer<Client> action) {
        getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(c -> !c.equals(client))
            .forEach(action);
    }

    private boolean shouldProcessRequest(SocketEventRequest request) {
        if (request.isFromLoggedClient()) return true;
        return request.type().equals(SocketEventType.LOGIN);
    }

    private Optional<Client> findClientByNumber(String number) {
        return getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.number().equalsIgnoreCase(number))
            .findFirst();
    }

    private Optional<Client> findClientById(Long id) {
        return getConnections()
            .stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.id().equals(id))
            .findFirst();
    }

    private <T extends EventData> void sendEvent(Client client, SocketEventResponse<T> event) {
        if (client.socket().isClosed()) {
            logInfo("Cliente deslogado, ignorando envio de evento");
            return;
        }

        String content = GsonUtils.toJson(event);
        logInfo("Sending: " + content);
        client.socket().send(content);
    }

}
