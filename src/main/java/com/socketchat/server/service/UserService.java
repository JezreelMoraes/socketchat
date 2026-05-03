package com.socketchat.server.service;

import java.util.List;

import com.socketchat.communs.PhoneNumber;
import com.socketchat.server.model.User;

public class UserService extends BaseService {

    public User create(String username, String number, String avatar) {
        return withNewTransaction(entityManager -> {
            User user = new User(username, new PhoneNumber(number), avatar);
            entityManager.persist(user);
            return user;
        });
    }

    public User findById(Long id) {
        return query(entityManager -> {
            return entityManager.find(User.class, id);
        });
    }

    public User findByNumber(String number) {
        return query(entityManager -> {
            return entityManager.find(User.class, new PhoneNumber(number));
        });
    }

    public List<User> findAll() {
        return query(entityManager -> {
            return entityManager.createQuery("FROM User", User.class).getResultList();
        });
    }
}
