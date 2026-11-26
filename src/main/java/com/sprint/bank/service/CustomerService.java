package com.sprint.bank.service;

import com.sprint.bank.entity.CustomerProfile;
import com.sprint.bank.repository.CustomerProfileRepository;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerProfileRepository repo;

    public CustomerService(CustomerProfileRepository r) {
        repo = r;
    }

    public CustomerProfile get(String email) {
        return repo.findByUserEmail(email).orElseThrow(() -> new BankingException("Profile not found", HttpStatus.NOT_FOUND));
    }

    public CustomerProfile update(String email, String name, String phone, String address) {
        var p = get(email);
        p.setFullName(name);
        p.setPhone(phone);
        p.setAddress(address);
        return repo.save(p);
    }
}
