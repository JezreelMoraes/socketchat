package com.socketchat.server.model;

import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Entity
@Getter
@AllArgsConstructor
@Table(
    uniqueConstraints = @UniqueConstraint(columnNames = "unique_key")
)
public class Conversation extends BaseEntity {

    @Column(nullable = false)
    private boolean isGroup;

    @Column
    private String name;

    @Column(name = "unique_key", unique = true)
    private String uniqueKey;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL)
    private Set<ConversationParticipant> participants;

    public Conversation() { }
}
