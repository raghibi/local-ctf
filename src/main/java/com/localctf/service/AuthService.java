package com.localctf.service;

import com.localctf.model.Role;
import com.localctf.model.User;
import com.localctf.dao.UserDAO;

import java.sql.Timestamp;

public class AuthService {

    private final UserDAO userDAO;
    private final JwtService jwtService;

    public AuthService() {
        this.userDAO = new UserDAO();
        this.jwtService = new JwtService();
    }

    public User register(String username, String email, String password) {
        // Simple validation
        if (username == null || email == null || password == null) {
            throw new IllegalArgumentException("Fields cannot be null");
        }

        // Check if user already exists
        if (userDAO.getUserByUsername(username) != null) {
            throw new IllegalArgumentException("User already exists");
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setRole(Role.USER); // Default to regular user
        newUser.setActive(true);
        newUser.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        // We use setPassword here. In a real scenario, hash the password.
        newUser.setPassword(password);

        // Save user
        userDAO.createUser(newUser);

        return newUser;
    }

    public String login(String email, String password) {
        // The diagram specified login(email: String, password: String)
        User user = userDAO.getUserByEmail(email);
        if (user != null && user.verifyPassword(password)) {
            // Provide token on successful login
            return jwtService.generateToken(user);
        }
        // Throwing error or returning null based on failure
        return null;
    }

    public void logout(String token) {
        // In a stateless JWT system, logout is mostly handled client-side
        // by deleting the token. If blacklisting is needed, implement it here.
    }
}
