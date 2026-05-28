package com.socketchat.api.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.socketchat.api.model.Contact;
import com.socketchat.api.model.User;

public interface ContactRepository extends JpaRepository<Contact, UUID> {
    List<Contact> findByOwner(User owner);
    Optional<Contact> findByOwnerAndId(User owner, UUID id);
}
