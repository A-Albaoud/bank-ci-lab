package com.trainingbank;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Training-only login. A real bank would never keep PINs in code. */
@Service
public class SessionService {
    private static final Map<String, String> PINS = Map.of("customer1", "1234", "customer2", "5678");
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public String login(String username, String pin) {
        if (username == null || pin == null || !pin.equals(PINS.get(username))) {
            throw new BankException(401, "BAD_CREDENTIALS", "Wrong username or PIN");
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, username);
        return token;
    }

    public String requireUser(String authorization) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring("Bearer ".length()) : "";
        String username = sessions.get(token);
        if (username == null) {
            throw new BankException(401, "NOT_LOGGED_IN", "Log in first");
        }
        return username;
    }
}
