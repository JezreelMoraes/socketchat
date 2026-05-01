package com.SocketChat.communs;

public class SocketEventBuilder {

    public static SocketEvent message(String from, String message) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.MESSAGE);
        socketEvent.addData(SocketEvent.DataType.FROM, from);
        socketEvent.addData(SocketEvent.DataType.CONTENT, message);
        return socketEvent;
    }

    public static SocketEvent clientAnnounce(String name) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.CLIENT_ON);
        socketEvent.addData(SocketEvent.DataType.CONTENT, name);
        return socketEvent;
    }

}
