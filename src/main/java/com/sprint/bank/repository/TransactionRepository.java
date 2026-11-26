package com.sprint.bank.repository;

import com.sprint.bank.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface TransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findByAccountCustomerUserEmailOrderByTimestampDesc(String email);

    List<BankTransaction> findAllByOrderByTimestampDesc();
}
