package com.socketchat.server.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Entity
@Getter
@AllArgsConstructor
public class Conversation extends BaseEntity {

    @Column(nullable = false)
    private boolean isGroup;

    @Column
    private String name;

    @ManyToMany
    @JoinTable(
        name = "conversation_participant",
        joinColumns = @JoinColumn(name = "conversation_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> participants;

    public Conversation() { }
}
