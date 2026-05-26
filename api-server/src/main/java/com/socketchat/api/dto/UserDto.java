package com.socketchat.api.dto;

import com.socketchat.api.model.User;

import java.util.UUID;

public record UserDto(
    UUID id,
    String username,
    String email,
    String displayName,
    String avatarUrl
) {
    public static UserDto from(User user) {
        return new UserDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getDisplayName(),
            user.getAvatarUrl()
        );
    }
}
