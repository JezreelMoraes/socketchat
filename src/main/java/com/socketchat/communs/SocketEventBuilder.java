package com.socketchat.communs;

import com.socketchat.server.UserLogin;

public class SocketEventBuilder {

    public static SocketEvent message(String from, String message) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.MESSAGE);
        socketEvent.addData(SocketEvent.DataType.FROM, from);
        socketEvent.addData(SocketEvent.DataType.CONTENT, message);
        return socketEvent;
    }

    public static SocketEvent clientOn(UserLogin userLogin) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.CLIENT_ON);
        socketEvent.addData(SocketEvent.DataType.CONTENT, userLogin);
        return socketEvent;
    }

    public static SocketEvent clientOff(UserLogin userLogin) {
        SocketEvent socketEvent = new SocketEvent(SocketEvent.Type.CLIENT_OFF);
        socketEvent.addData(SocketEvent.DataType.CONTENT, userLogin);
        return socketEvent;
    }

}
