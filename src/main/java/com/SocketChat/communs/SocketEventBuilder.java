package com.SocketChat.communs;

import com.SocketChat.server.ClientData;

public class SocketEventBuilder {

    public static SocketEvent newClientAnnounce(ClientData clientData) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.EventType.CLIENT_IN);
        socketEvent.addData(SocketEvent.DataType.CONTENT, clientData);
        return socketEvent;
    }

}
