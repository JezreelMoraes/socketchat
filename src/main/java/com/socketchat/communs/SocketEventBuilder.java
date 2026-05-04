package com.socketchat.communs;

import com.socketchat.communs.enums.SocketEventType;
import com.socketchat.server.MessageEvent;
import com.socketchat.server.UserLoginEvent;
import com.socketchat.server.model.User;

public class SocketEventBuilder {

    public static SocketEventResponse<MessageEvent> message(MessageEvent event) {
        return new SocketEventResponse<>(SocketEventType.MESSAGE, event);
    }

    public static SocketEventResponse<UserLoginEvent> clientOn(User user) {
        return new SocketEventResponse<>(SocketEventType.CLIENT_ON, UserLoginEvent.fromUser(user));
    }

    public static SocketEventResponse<UserLoginEvent> clientOff(User user) {
        return new SocketEventResponse<>(SocketEventType.CLIENT_OFF, UserLoginEvent.fromUser(user));
    }

}
