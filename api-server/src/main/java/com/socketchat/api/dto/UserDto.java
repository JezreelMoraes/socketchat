package com.socketchat.api.dto;

import java.util.UUID;

import com.socketchat.api.model.User;

public record UserDto(
    UUID id,
    String username,
    String phoneNumber,
    String avatarUrl
) {
    public static UserDto from(User user) {
        return new UserDto(
            user.getId(),
            user.getUsername(),
            user.getPhoneNumber(),
            user.getAvatarUrl()
        );
    }
}
