package com.smarthome.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

public class AccountService {
    private final Map<String, User> usersByName = new HashMap<>();
    private final Map<String, String> passwordHashes = new HashMap<>();
    private int counter = 0;

    public User register(String username, String displayName, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        String key = username.trim().toLowerCase();
        if (usersByName.containsKey(key)) {
            throw new IllegalArgumentException("Username already taken");
        }
        String name = (displayName == null || displayName.isBlank()) ? username.trim() : displayName.trim();
        User user = new User("u" + (++counter), key, name);
        usersByName.put(key, user);
        passwordHashes.put(key, hash(key, password));
        return user;
    }

    public User login(String username, String password) {
        String key = username == null ? "" : username.trim().toLowerCase();
        User user = usersByName.get(key);
        if (user == null || password == null || !passwordHashes.get(key).equals(hash(key, password))) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(usersByName.get(username.trim().toLowerCase()));
    }

    // Simulated storage only: the username acts as a salt. A real app would use bcrypt or Argon2.
    private String hash(String username, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((username + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}