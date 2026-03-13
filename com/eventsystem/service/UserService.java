package com.eventsystem.service;

import com.eventsystem.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UserService {
    private Map<String, User> users;

    public UserService() {
        this.users = new HashMap<>();
        // Adicionar um usuário padrão para testes
        User defaultUser = new User(UUID.randomUUID().toString(), "testuser", "password123", "test@example.com");
        users.put(defaultUser.getId(), defaultUser);
    }

    public User registerUser(String username, String password, String email) {
        // Verificar se o username já existe
        if (users.values().stream().anyMatch(u -> u.getUsername().equals(username))) {
            System.out.println("Nome de usuário já existe.");
            return null;
        }
        String id = UUID.randomUUID().toString();
        User newUser = new User(id, username, password, email);
        users.put(id, newUser);
        System.out.println("Usuário " + username + " registrado com sucesso!");
        return newUser;
    }

    public User authenticateUser(String username, String password) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username) && user.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public User getUserById(String userId) {
        return users.get(userId);
    }

    public Map<String, User> getAllUsers() {
        return users;
    }
}