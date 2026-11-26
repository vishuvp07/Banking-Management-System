package com.sprint.bank.service;

import com.sprint.bank.entity.*;
import com.sprint.bank.repository.*;
import com.sprint.bank.dto.AccountRequest;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.security.SecureRandom;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository a, CustomerProfileRepository p) {
        accounts = a;
        profiles = p;
    }

    @Transactional
    public Account open(String email, AccountRequest r) {
        CustomerProfile p = profiles.findByUserEmail(email).orElseThrow(() -> new BankingException("Customer profile not found", HttpStatus.NOT_FOUND));
        Account a = new Account();
        a.setCustomer(p);
        a.setType(r.getType());
        a.setAccountNumber("DB" + (1000000000L + Math.abs(random.nextLong() % 8999999999L)));
        return accounts.save(a);
    }

    public List<Account> mine(String email) {
        return accounts.findByCustomerUserEmail(email);
    }

    public Account owned(String email, Long id) {
        return mine(email).stream().filter(a -> a.getId().equals(id)).findFirst().orElseThrow(() -> new BankingException("Account not found", HttpStatus.NOT_FOUND));
    }
}
