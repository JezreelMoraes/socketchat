package com.socketchat.api.utils;

import java.util.Optional;
import java.util.UUID;

import org.hibernate.annotations.NotFound;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.socketchat.api.model.User;
import com.socketchat.api.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RequestUtils {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        String userId = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        return userRepository.findById(UUID.fromString(userId)).orElseThrow(() ->
            new RuntimeException("Usuário não encontrado")
        );
    }
}