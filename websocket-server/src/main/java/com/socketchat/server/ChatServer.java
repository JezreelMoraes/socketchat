package com.socketchat.server;

import java.net.InetSocketAddress;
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
import com.socketchat.communs.enums.SocketEventType;
import com.socketchat.server.service.MessageService;
import com.socketchat.server.service.UserService;

import lombok.Getter;

@Getter
public class ChatServer extends WebSocketServer implements Loggable {

    private final UserService userService;
    private final MessageService messageService;

    public static void main(String[] args) throws Exception {
        DatabaseUtils.init();
        new ChatServer(8081).start();
    }

    public ChatServer(int port) {
        super(new InetSocketAddress(port));

        this.userService = new UserService(this);
        this.messageService = new MessageService(this);
    }

    @Override
    public void onOpen(WebSocket socket, ClientHandshake handshake) {
        logInfo("Connecting: " + socket.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket socket, String message) {
        logInfo("Receiving: " + message);

        RawSocketEventRequest event = GsonUtils.fromJson(message, RawSocketEventRequest.class);
        handleRequest(new SocketEventRequest(socket, event));
    }

    @Override
    public void onClose(WebSocket socket, int code, String reason, boolean remote) {
        logInfo("Desconectou: " + socket.getRemoteSocketAddress());

        Client client = socket.getAttachment();
        if (client == null) return;

        userService.announceClientOff(socket.getAttachment());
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

    public Optional<Client> findClientByNumber(String number) {
        return getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.number().equalsIgnoreCase(number))
            .findFirst();
    }

    public Optional<Client> findClientById(Long id) {
        return getConnections()
            .stream()
            .map(s -> (Client) s.getAttachment())
            .filter(client -> client != null && client.id().equals(id))
            .findFirst();
    }

    public <T extends EventData> void sendEvent(Client client, SocketEventResponse<T> event) {
        if (client.socket().isClosed()) {
            logInfo("Cliente deslogado, ignorando envio de evento");
            return;
        }

        String content = GsonUtils.toJson(event);
        logInfo("Sending: " + content);
        client.socket().send(content);
    }

    public void forEachOtherClient(Client client, Consumer<Client> action) {
        getConnections().stream()
            .map(s -> (Client) s.getAttachment())
            .filter(c -> !c.equals(client))
            .forEach(action);
    }

    private void handleRequest(SocketEventRequest request) {
        if (!shouldProcessRequest(request)) {
            logInfo("Ignorando cliente não logado");
            return;
        }

        switch (request.type()) {
            case LOGIN -> handle(request, UserLoginEvent.class, userService::doLogin);
            case SEND_MESSAGE -> handle(request, MessageEvent.class, messageService::handleMessageEvent);
            case UPLOAD_FILE -> handle(request, FileEvent.class, this::sendFile);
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

    private void sendFile(EventContext<FileEvent> eventContext) {
        logInfo("Enviando arquivo...");
    }

    private boolean shouldProcessRequest(SocketEventRequest request) {
        if (request.isFromLoggedClient()) return true;
        return request.type().equals(SocketEventType.LOGIN);
    }

}
