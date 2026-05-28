package com.socketchat.api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.socketchat.api.dto.ContactDto;
import com.socketchat.api.dto.request.ContactRequest;
import com.socketchat.api.model.User;
import com.socketchat.api.service.ContactService;
import com.socketchat.api.utils.RequestUtils;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;
    private final RequestUtils requestUtils;

    @PostMapping
    public ResponseEntity<ContactDto> create(@Valid @RequestBody ContactRequest.Create request) {
        User user = requestUtils.getCurrentUser();
        return ResponseEntity.ok(contactService.create(user, request));
    }

    @GetMapping
    public ResponseEntity<List<ContactDto>> listAll() {
        User user = requestUtils.getCurrentUser();
        return ResponseEntity.ok(contactService.findAll(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDto> findById(@PathVariable UUID id) {
        User user = requestUtils.getCurrentUser();
        return ResponseEntity.ok(contactService.findById(user, id));
    }
}
