package com.SocketChat.server;

import java.net.ServerSocket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

import com.SocketChat.communs.Loggable;
import com.SocketChat.communs.Message;
import com.SocketChat.communs.MessageBuilder;

public class Server extends Loggable {

    private static final int PORT_NUMBER = 4000;
    private static final Map<String, Client> CLIENTS_MAP = new HashMap<>();

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT_NUMBER)) {
            logInfo("Rodando na porta: " + PORT_NUMBER);

            while (!serverSocket.isClosed()) {
                acceptNewUser(serverSocket);
            }
        } catch (Throwable e) {
            logError("Erro inesperado: " + e + "\n finalizando servidor...");
        }
    }

    public static Client findClient(String clientId) {
        return CLIENTS_MAP.getOrDefault(clientId, null);
    }

    public void addClient(Client client) {
        CLIENTS_MAP.put(client.getId(), client);
    }

    public void removeClient(Client client) {
        CLIENTS_MAP.remove(client.getId());
    }

    public void processMessage(Client client, Message message) {
        final String ignoredMessage = "Ignorando mensagem de " + client.buildInfo();

        String toId = message.getData(Message.DataType.TO_ID);
        if (toId == null || toId.isEmpty()) {
            logInfo(ignoredMessage + " - toId não informado");
            return;
        }

        Client toClient = findClient(toId);
        if (toClient == null) {
            logInfo(ignoredMessage + " - cliente " + toId + "não encontrado");
            return;
        }

        toClient.sendMessage(message);
    }

    private void acceptNewUser(ServerSocket server) {
        try (Client client = new Client(server.accept())) {
            addClient(client);

            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    logInfo("Conectando " + client.buildInfo());
                    client.sendMessage(MessageBuilder.buildHandShake(client));
                    client.start(this::processMessage);
                } catch (Throwable e) {
                    logInfo("Desconectando " + client.buildInfo());
                    removeClient(client);
                }
            });
        } catch (Throwable e) {
            logError("Erro aceitar conexão: " + e);
        }
    }

    @Override
    protected String buildInfo() {
        return "[Server]";
    }
}
