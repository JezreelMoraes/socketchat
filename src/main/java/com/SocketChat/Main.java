package com.SocketChat;

import com.SocketChat.server.ChatServer;

public class Main {

    private static final int PORT_NUMBER = 4000;

    public static void main(String[] args) {
        new ChatServer(PORT_NUMBER).start();
    }
}