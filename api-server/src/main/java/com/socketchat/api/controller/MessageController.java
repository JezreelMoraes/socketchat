package com.socketchat.api.controller;

import com.socketchat.api.dto.MessageDto;
import com.socketchat.api.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * Endpoint chamado exclusivamente pelo websocket-server.
     * Persiste a mensagem após ela ter sido entregue em tempo real.
     */
    @PostMapping
    public ResponseEntity<MessageDto.Response> save(@Valid @RequestBody MessageDto.SaveRequest request) {
        return ResponseEntity.ok(messageService.save(request));
    }

    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<Page<MessageDto.Response>> history(
        @PathVariable UUID conversationId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(messageService.findByConversation(conversationId, page, size));
    }
}
