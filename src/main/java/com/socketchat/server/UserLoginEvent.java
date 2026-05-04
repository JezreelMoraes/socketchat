package com.socketchat.server;

import com.socketchat.communs.EventData;
import com.socketchat.server.model.User;

public record UserLoginEvent(String name, String number) implements EventData {
    public static UserLoginEvent fromUser(User user) {
        return new UserLoginEvent(user.getName(), user.getNumber().getValue());
    }
}
