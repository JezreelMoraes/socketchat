package com.socketchat.server;

import com.socketchat.communs.EventData;
import com.socketchat.server.model.User;

public record UserLoginEvent(String username, String number) implements EventData {
    public UserLoginEvent(User user) {
        this(user.getUsername(), user.getNumber().getValue());
    }
}
