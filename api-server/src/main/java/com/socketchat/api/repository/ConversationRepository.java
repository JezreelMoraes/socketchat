package com.socketchat.api.repository;

import com.socketchat.api.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @Query("""
        SELECT c FROM Conversation c
        JOIN c.participants p
        WHERE p.id = :userId
        ORDER BY c.updatedAt DESC
    """)
    List<Conversation> findAllByParticipantId(@Param("userId") UUID userId);

    // Busca conversa privada (não-grupo) entre dois usuários
    @Query("""
        SELECT c FROM Conversation c
        JOIN c.participants p1
        JOIN c.participants p2
        WHERE c.isGroup = false
          AND p1.id = :userId1
          AND p2.id = :userId2
    """)
    Optional<Conversation> findPrivateConversation(
        @Param("userId1") UUID userId1,
        @Param("userId2") UUID userId2
    );
}
