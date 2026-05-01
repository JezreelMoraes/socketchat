package com.SocketChat.communs;

import com.SocketChat.server.Client;

public class SocketEventBuilder {

    public static SocketEvent newClientAnnounce(Client client) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.CLIENT_ON);
        socketEvent.addData(SocketEvent.DataType.CONTENT, client);
        return socketEvent;
    }

    public static SocketEvent message(String from, String message) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.MESSAGE);
        socketEvent.addData(SocketEvent.DataType.FROM, from);
        socketEvent.addData(SocketEvent.DataType.CONTENT, message);
        return socketEvent;
    }

}
