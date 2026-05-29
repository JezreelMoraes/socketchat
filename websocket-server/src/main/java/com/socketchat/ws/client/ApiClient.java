package com.socketchat.ws.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.socketchat.ws.model.MessageSaveRequest;
import com.socketchat.ws.model.MessageSaveResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiClient {

    private final RestTemplate restTemplate;

    @Value("${api-server.base-url}")
    private String apiBaseUrl;

    public MessageSaveResponse saveMessage(MessageSaveRequest request) {
        try {
            ResponseEntity<MessageSaveResponse> response = restTemplate.postForEntity(
                apiBaseUrl + "/messages",
                request,
                MessageSaveResponse.class
            );
            return response.getBody();
        } catch (Exception e) {
            log.error("Erro ao persistir mensagem no api-server: {}", e.getMessage());
            return null;
        }
    }

    public boolean isParticipant(UUID conversationId, UUID userId) {
        try {
            ResponseEntity<Boolean> response = restTemplate.getForEntity(
                apiBaseUrl + "/conversations/{conversationId}/is-participant/{userId}",
                Boolean.class,
                conversationId,
                userId
            );
            return Boolean.TRUE.equals(response.getBody());
        } catch (Exception e) {
            log.error("Erro ao validar participante: {}", e.getMessage());
            return false;
        }
    }
}
