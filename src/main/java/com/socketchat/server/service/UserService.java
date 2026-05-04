package com.socketchat.server.service;

import java.util.List;
import java.util.Optional;

import com.socketchat.communs.PhoneNumber;
import com.socketchat.server.UserLoginEvent;
import com.socketchat.server.model.User;

public class UserService extends BaseService {

    public static User create(UserLoginEvent userLoginEvent) {
        return withNewTransaction(entityManager -> {
            User user = new User(userLoginEvent.name(), new PhoneNumber(userLoginEvent.number()), null);
            entityManager.persist(user);
            return user;
        });
    }

    public static User create(String username, String number, String avatar) {
        return withNewTransaction(entityManager -> {
            User user = new User(username, new PhoneNumber(number), avatar);
            entityManager.persist(user);
            return user;
        });
    }

    public static Optional<User> findById(Long id) {
        return query(entityManager -> {
            return Optional.of(entityManager.find(User.class, id));
        });
    }

    public static Optional<User> findByNumber(String number) {
        return query(entityManager -> {
            return entityManager.createQuery(
                    "SELECT u FROM User u WHERE u.number = :number",
                    User.class
                )
                .setParameter("number", new PhoneNumber(number))
                .getResultStream()
                .findFirst();
        });
    }

    public static List<User> findAll() {
        return query(entityManager -> {
            return entityManager.createQuery("FROM User", User.class).getResultList();
        });
    }
}
