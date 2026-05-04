package com.socketchat.server.service;

import java.util.function.Function;

import com.socketchat.communs.Loggable;
import com.socketchat.server.DatabaseUtils;

import jakarta.persistence.EntityManager;

public abstract class BaseService implements Loggable {

    protected static <T> T withNewTransaction(Function<EntityManager, T> fn) {
        EntityManager entityManager = DatabaseUtils.getEntityManager();

        try {
            entityManager.getTransaction().begin();

            T result = fn.apply(entityManager);

            entityManager.getTransaction().commit();
            return result;

        } catch (Throwable throwable) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw throwable;
        } finally {
            entityManager.close();
        }
    }

    protected static <T> T query(Function<EntityManager, T> fn) {
        EntityManager entityManager = DatabaseUtils.getEntityManager();

        try {
            return fn.apply(entityManager);
        } finally {
            entityManager.close();
        }
    }
}
