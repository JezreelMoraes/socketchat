package com.socketchat.server.model;

import com.socketchat.communs.PhoneNumber;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Entity
@Getter
@AllArgsConstructor
public class User extends BaseEntity {

    @Column(nullable = false)
    private String username;

    @Embedded
    @AttributeOverride(
        name = "value",
        column = @Column(name = "number", nullable = false, unique = true, length = 11)
    )
    private PhoneNumber number;

    private String avatar;

    public User() { }
}
