package org.example.service;

import org.example.dao.UserDao;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.util.JwtUtil;
import org.example.util.PasswordHasher;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User register(String username, String password, UserRole role) {
        if (role == UserRole.ADMIN && userDao.adminExists()) {
            throw new IllegalStateException("Admin already exists");
        }
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(PasswordHasher.hash(password));
        u.setRole(role);
        return userDao.create(u);
    }

    public String login(String username, String password) {
        Optional<User> opt = userDao.findByUsername(username);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        User u = opt.get();
        if (!u.getPasswordHash().equals(PasswordHasher.hash(password))) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return JwtUtil.generateToken(u.getUsername(), u.getRole());
    }
}
