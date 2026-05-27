package com.socketchat.api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.socketchat.api.dto.ConversationDto;
import com.socketchat.api.security.JwtService;
import com.socketchat.api.service.ConversationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final JwtService jwtService;

    @GetMapping
    public ResponseEntity<List<ConversationDto.Response>> listMine(
        @RequestHeader("X-User-Id") UUID userId
    ) {
        return ResponseEntity.ok(conversationService.findAllForUser(userId));
    }

    @PostMapping("/private")
    public ResponseEntity<ConversationDto.Response> openPrivate(
        @RequestHeader("X-User-Id") UUID requesterId,
        @RequestBody ConversationDto.CreatePrivateRequest request
    ) {
        return ResponseEntity.ok(conversationService.getOrCreatePrivate(requesterId, request.targetUserId()));
    }

    @PostMapping("/group")
    public ResponseEntity<ConversationDto.Response> createGroup(
        @RequestHeader("X-User-Id") UUID creatorId,
        @Valid @RequestBody ConversationDto.CreateGroupRequest request
    ) {
        return ResponseEntity.ok(conversationService.createGroup(creatorId, request));
    }

    // Usado internamente pelo websocket-server para validar acesso
    @GetMapping("/{conversationId}/is-participant/{userId}")
    public ResponseEntity<Boolean> isParticipant(
        @PathVariable UUID conversationId,
        @PathVariable UUID userId
    ) {
        return ResponseEntity.ok(conversationService.isParticipant(conversationId, userId));
    }
}
