package com.socketchat.communs;

import com.socketchat.communs.enums.SocketEventType;
import com.socketchat.server.MessageEvent;
import com.socketchat.server.UserLoginEvent;
import com.socketchat.server.model.User;

public class SocketEventBuilder {

    public static SocketEventResponse<MessageEvent> message(MessageEvent event) {
        return new SocketEventResponse<>(SocketEventType.SEND_MESSAGE, event);
    }

    public static SocketEventResponse<UserLoginEvent> clientOn(User user) {
        return new SocketEventResponse<>(SocketEventType.CONTACT_ON, new UserLoginEvent(user));
    }

    public static SocketEventResponse<UserLoginEvent> clientOff(User user) {
        return new SocketEventResponse<>(SocketEventType.CONTACT_OFF, new UserLoginEvent(user));
    }

    public static SocketEventResponse<UserLoginEvent> createContact(String name, String number) {
        return new SocketEventResponse<>(SocketEventType.CONTACT_OFF, new UserLoginEvent(name, number));
    }

}
