package com.socketchat.server;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DatabaseUtils {

    private static final EntityManagerFactory entityManagerFactory =
        Persistence.createEntityManagerFactory("socketchatPU");

    public static void init() {
        EntityManager entityManager = getEntityManager();
        entityManager.getTransaction().begin();
        entityManager.getTransaction().commit();
        entityManager.close();
    }

    public static EntityManager getEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

}
