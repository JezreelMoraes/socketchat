package com.socketchat.server;

import com.socketchat.server.model.User;

public record UserLogin(
    String name,
    String number
) {
    public static UserLogin fromUser(User user) {
        return new UserLogin(user.getName(), user.getNumber().getValue());
    }
}
