package com.sprint.bank.service;

import com.sprint.bank.dto.RegisterRequest;
import com.sprint.bank.entity.*;
import com.sprint.bank.repository.*;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;
    private final CustomerProfileRepository profiles;
    private final PasswordEncoder encoder;

    public UserService(UserRepository u, CustomerProfileRepository p, PasswordEncoder e) {
        users = u;
        profiles = p;
        encoder = e;
    }

    @Transactional
    public User register(RegisterRequest r) {
        if (users.existsByEmail(r.getEmail()))
            throw new BankingException("Email is already registered", HttpStatus.CONFLICT);
        User u = new User();
        u.setEmail(r.getEmail().toLowerCase());
        u.setPassword(encoder.encode(r.getPassword()));
        u.setRole(Role.CUSTOMER);
        CustomerProfile p = new CustomerProfile();
        p.setFullName(r.getFullName());
        p.setPhone(r.getPhone());
        p.setAddress(r.getAddress());
        p.setUser(u);
        u.setProfile(p);
        return users.save(u);
    }
}
