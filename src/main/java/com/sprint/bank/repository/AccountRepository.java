package com.sprint.bank.repository;

import com.sprint.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByCustomerUserEmail(String email);

    Optional<Account> findByAccountNumber(String number);
}
