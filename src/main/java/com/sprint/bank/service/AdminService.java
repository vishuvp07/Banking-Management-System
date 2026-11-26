package com.sprint.bank.service;

import com.sprint.bank.entity.*;
import com.sprint.bank.repository.*;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private final UserRepository users;
    private final AccountRepository accounts;
    private final TransactionRepository txs;

    public AdminService(UserRepository u, AccountRepository a, TransactionRepository t) {
        users = u;
        accounts = a;
        txs = t;
    }

    public List<User> customers() {
        return users.findAll().stream().filter(u -> u.getRole() == Role.CUSTOMER).toList();
    }

    public List<Account> accounts() {
        return accounts.findAll();
    }

    public List<BankTransaction> filter(String type, String from, String to) {
        return txs.findAllByOrderByTimestampDesc().stream().filter(t -> type == null || type.isBlank() || t.getType().name().equalsIgnoreCase(type)).filter(t -> from == null || from.isBlank() || !t.getTimestamp().toLocalDate().isBefore(LocalDate.parse(from))).filter(t -> to == null || to.isBlank() || !t.getTimestamp().toLocalDate().isAfter(LocalDate.parse(to))).collect(Collectors.toList());
    }

    public Account status(Long id, AccountStatus status) {
        Account a = accounts.findById(id).orElseThrow(() -> new BankingException("Account not found", HttpStatus.NOT_FOUND));
        a.setStatus(status);
        return accounts.save(a);
    }
}
