package com.socketchat.api.dto;

import java.util.Optional;
import java.util.UUID;

import com.socketchat.api.model.Contact;
import com.socketchat.api.model.User;

public record ContactDto(
    UUID id,
    String name,
    String phoneNumber,
    String avatarUrl
) {
    public static ContactDto from(Contact contact) {
        return new ContactDto(
            contact.getId(),
            contact.getName(),
            contact.getPhoneNumber(),
            Optional.ofNullable(contact.getContactUser())
                .map(User::getAvatarUrl)
                .orElse(null)
        );
    }
}
