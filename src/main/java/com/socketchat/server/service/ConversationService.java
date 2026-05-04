package com.socketchat.server.service;

import java.util.Optional;
import java.util.Set;

import com.socketchat.server.model.Conversation;
import com.socketchat.server.model.ConversationParticipant;
import com.socketchat.server.model.User;

import jakarta.persistence.EntityManager;

public class ConversationService extends BaseService {

    public static Optional<Conversation> findPrivate(Long userAId, Long userBId) {
        String key = generatePrivateKey(userAId, userBId);

        return query(em ->
            em.createQuery("""
                SELECT c FROM Conversation c
                WHERE c.uniqueKey = :key
            """, Conversation.class)
                .setParameter("key", key)
                .getResultStream()
                .findFirst()
        );
    }

    public static Conversation findOrCreatePrivate(User userA, User userB) throws RuntimeException {
        final String key = generatePrivateKey(userA.getId(), userB.getId());

        return withNewTransaction(entityManager -> {
            Optional<Conversation> existing = findByKey(entityManager, key);
            if (existing.isPresent()) return existing.get();

            try {
                Conversation conversation = new Conversation(false, null, key, null);;
                entityManager.persist(conversation);

                if (userA.getId().equals(userB.getId())) {
                    entityManager.persist(new ConversationParticipant(conversation, userA, false));
                } else {
                    entityManager.persist(new ConversationParticipant(conversation, userA, false));
                    entityManager.persist(new ConversationParticipant(conversation, userB, false));
                }

                return conversation;
            } catch (Exception exception) {
                return findByKey(entityManager, key).orElseThrow(() -> new RuntimeException(exception));
            }
        });
    }

    public static Conversation createGroup(String name, Set<User> users) {
        return withNewTransaction(entityManager -> {

            Conversation conversation = new Conversation(false, name, null, null);
            entityManager.persist(conversation);

            for (User user : users) {
                entityManager.persist(new ConversationParticipant(conversation, user, false));
            }

            return conversation;
        });
    }

    public static void addParticipant(Long conversationId, User user, boolean admin) {
        withNewTransaction(entityManager -> {
            Conversation conversation = entityManager.find(Conversation.class, conversationId);

            boolean exists = entityManager.createQuery("""
                SELECT COUNT(cp) > 0
                FROM ConversationParticipant cp
                WHERE cp.conversation.id = :cid
                  AND cp.user.id = :uid
            """, Boolean.class)
                .setParameter("cid", conversationId)
                .setParameter("uid", user.getId())
                .getSingleResult();

            if (exists) return null;

            entityManager.persist(new ConversationParticipant(conversation, user, admin));

            return null;
        });
    }

    public static void removeParticipant(Long conversationId, Long userId) {
        withNewTransaction(entityManager -> {
            return entityManager.createQuery("""
                DELETE FROM ConversationParticipant cp
                WHERE cp.conversation.id = :cid
                  AND cp.user.id = :uid
            """).setParameter("cid", conversationId)
                .setParameter("uid", userId)
                .executeUpdate();
        });
    }

    private static Optional<Conversation> findByKey(EntityManager em, String key) {
        return em.createQuery("""
            SELECT c FROM Conversation c WHERE c.uniqueKey = :key
        """, Conversation.class)
            .setParameter("key", key)
            .getResultStream()
            .findFirst();
    }

    private static String generatePrivateKey(Long a, Long b) {
        return a < b ? a + "-" + b : b + "-" + a;
    }

    @Override
    public String buildInfo() {
        return "[ConversationService]";
    }
}
