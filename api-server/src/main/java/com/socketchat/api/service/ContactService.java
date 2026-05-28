package com.socketchat.api.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.socketchat.api.dto.ContactDto;
import com.socketchat.api.dto.request.ContactRequest;
import com.socketchat.api.model.Contact;
import com.socketchat.api.model.User;
import com.socketchat.api.repository.ContactRepository;
import com.socketchat.api.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final UserRepository userRepository;
    private final ContactRepository contactRepository;

    @Transactional
    public ContactDto create(User user, ContactRequest.Create request) {
        User contactUser = userRepository.findByPhoneNumber(request.phoneNumber())
            .orElse(null);

        Contact contact = Contact.builder()
            .owner(user)
            .contactUser(contactUser)
            .phoneNumber(request.phoneNumber())
            .name(request.name())
            .build();

        return ContactDto.from(contactRepository.save(contact));
    }

    @Transactional(readOnly = true)
    public ContactDto findById(User user, UUID id) {
        Contact contact = contactRepository.findByOwnerAndId(user, id)
            .orElseThrow(() -> new IllegalArgumentException("Contato não encontrado: " + id));

        return ContactDto.from(contact);
    }

    @Transactional(readOnly = true)
    public List<ContactDto> findAll(User user) {
        return contactRepository.findByOwner(user).stream()
            .map(ContactDto::from)
            .toList();
    }
}
