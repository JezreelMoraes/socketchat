package com.SocketChat.communs;

import com.SocketChat.server.Client;

public class MessageBuilder {

    public static Message buildHandShake(Client client) {
        Message message = new Message("ChatServer");
        message.addData(Message.DataType.SUCCESS, true);
        message.addData(Message.DataType.MESSAGE, "handshake");
        message.addData(Message.DataType.TO_ID, client.getId());
        return message;
    }

}
