package com.sprint.bank.service;

import com.sprint.bank.repository.UserRepository;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.time.*;

@Service
public class PasswordResetService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Map<String, String> tokens = new java.util.concurrent.ConcurrentHashMap<>();

    public PasswordResetService(UserRepository u, PasswordEncoder e) {
        users = u;
        encoder = e;
    }

    public String create(String email) {
        users.findByEmail(email).orElseThrow(() -> new BankingException("No account found for this email", HttpStatus.NOT_FOUND));
        String token = UUID.randomUUID().toString();
        tokens.put(email, token);
        return token;
    }

    public void reset(String email, String token, String password) {
        if (!Objects.equals(tokens.get(email), token))
            throw new BankingException("Invalid or expired reset token", HttpStatus.BAD_REQUEST);
        var u = users.findByEmail(email).orElseThrow(() -> new BankingException("User not found", HttpStatus.NOT_FOUND));
        u.setPassword(encoder.encode(password));
        users.save(u);
        tokens.remove(email);
    }
}
