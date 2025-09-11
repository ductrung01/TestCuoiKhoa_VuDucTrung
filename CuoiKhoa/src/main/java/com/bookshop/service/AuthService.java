package com.bookshop.service;

import com.bookshop.model.User;

public class AuthService {
    public User login(String username, String password) {
        if (username == null || password == null)
            throw new IllegalArgumentException("username and password are required");

        if ("user".equals(username) && "pass".equals(password)) {
            return new User(1L, username, password, "Test User");
        }
        throw new IllegalArgumentException("invalid credentials");
    }
}
