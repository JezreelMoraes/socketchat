package com.socketchat.server.service;

import java.util.List;

import com.socketchat.communs.EventContext;
import com.socketchat.communs.PhoneNumber;
import com.socketchat.server.ChatServer;
import com.socketchat.server.CreateContactEvent;
import com.socketchat.server.UserLoginEvent;
import com.socketchat.server.model.Contact;
import com.socketchat.server.model.User;

public class ContactService extends BaseService {

    private final ChatServer server;

    public ContactService(ChatServer server) {
        this.server = server;
    }

    public void handleCreateContact(EventContext<UserLoginEvent> context) {

    }

    private Contact createContact(User owner, CreateContactEvent event) {
        return withNewTransaction(entityManager -> {
            User target = UserService.findByNumber(event.number()).orElse(null);

            Contact contact = new Contact(
                event.name(),
                target,
                owner,
                new PhoneNumber(event.number())
            );

            entityManager.persist(contact);

            return contact;
        });
    }

    private List<Contact> listOwnerContacts(User owner) {
        return query(entityManager -> {
            return entityManager.createQuery(
                "FROM Contact c WHERE c.owner.id = :id ORDER BY m.dateCreated ASC",
                Contact.class
            )
                .setParameter("id", owner.getId())
                .getResultList();
        });
    }

    @Override
    public String buildInfo() {
        return "[ContactService]";
    }
}
