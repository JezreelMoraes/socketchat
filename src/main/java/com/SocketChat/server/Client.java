package com.SocketChat.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;
import java.util.function.BiConsumer;

import com.SocketChat.communs.Loggable;
import com.SocketChat.communs.Message;

import lombok.Getter;

@Getter
public class Client extends Loggable implements java.io.Closeable {

    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private final String id;

    public Client(Socket socket) throws IOException {
        this.socket = socket;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());
        this.id = buildId(socket);
    }

    public void start(BiConsumer<Client, Message> processMessage) {
        while (!this.socket.isClosed()) {
            try {
                Message message = listenMessage();
                if (message == null) continue;

                logInfo("Recebendo mensagem:\n" + message);
                processMessage.accept(this, message);
            } catch (Exception e) {
                logError("Erro ao processar mensagem " + e);
            }
        }
    }

    public void sendMessage(Message message) {
        if (this.socket.isClosed()) return;

        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            logError("Erro ao enviar mensagem: " + e);
            close();
        }
    }

    public Message listenMessage() throws IOException, ClassNotFoundException {
        if (this.socket.isClosed()) return null;

        try {
            Object object = in.readObject();
            if (object instanceof Message message) return message;

            logError("Recebido objeto estranho: " + object.getClass());
            return null;
        } catch (EOFException e) {
            logError("Conexão encerrada pelo cliente");
            close();
            throw e;
        } catch (IOException | ClassNotFoundException e) {
            logError("Erro ao receber mensagem: " + e);
            close();
            throw e;
        }
    }

    @Override
    public String buildInfo() {
        return String.format("[Client@%s]", this.id);
    }

    @Override
    public void close() {
        try {
            if (socket == null) return;
            if (socket.isClosed()) return;

            socket.close();
        } catch (IOException e) {
            logError("Erro ao fechar conexão: " + e);
        }
    }

    private static String buildId(Socket socket) {
        return String.format("%s:%d",
            socket.getInetAddress().getHostAddress(),
            new Random().nextInt(100000)
        );
    }
}
