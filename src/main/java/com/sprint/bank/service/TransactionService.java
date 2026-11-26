package com.sprint.bank.service;

import com.sprint.bank.entity.*;
import com.sprint.bank.repository.*;
import com.sprint.bank.dto.*;
import com.sprint.bank.exception.BankingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class TransactionService {
    private final AccountService accountService;
    private final AccountRepository accounts;
    private final TransactionRepository txs;

    public TransactionService(AccountService a, AccountRepository ar, TransactionRepository t) {
        accountService = a;
        accounts = ar;
        txs = t;
    }

    @Transactional
    public Account deposit(String email, Long id, MoneyRequest r) {
        Account a = accountService.owned(email, id);
        active(a);
        a.setBalance(a.getBalance().add(r.getAmount()));
        record(a, r.getAmount(), TransactionType.DEPOSIT, r.getDescription());
        return accounts.save(a);
    }

    @Transactional
    public Account withdraw(String email, Long id, MoneyRequest r) {
        Account a = accountService.owned(email, id);
        active(a);
        if (a.getBalance().compareTo(r.getAmount()) < 0)
            throw new BankingException("Insufficient balance", HttpStatus.BAD_REQUEST);
        a.setBalance(a.getBalance().subtract(r.getAmount()));
        record(a, r.getAmount(), TransactionType.WITHDRAW, r.getDescription());
        return accounts.save(a);
    }

    @Transactional
    public void transfer(String email, TransferRequest r) {
        Account from = accounts.findByAccountNumber(r.getFromAccount()).orElseThrow(() -> new BankingException("Source account not found", HttpStatus.NOT_FOUND));
        Account to = accounts.findByAccountNumber(r.getToAccount()).orElseThrow(() -> new BankingException("Destination account not found", HttpStatus.NOT_FOUND));
        if (!from.getCustomer().getUser().getEmail().equals(email))
            throw new BankingException("You do not own the source account", HttpStatus.FORBIDDEN);
        active(from);
        active(to);
        if (from.getBalance().compareTo(r.getAmount()) < 0)
            throw new BankingException("Insufficient balance", HttpStatus.BAD_REQUEST);
        if (from.getId().equals(to.getId()))
            throw new BankingException("Choose a different destination account", HttpStatus.BAD_REQUEST);
        from.setBalance(from.getBalance().subtract(r.getAmount()));
        to.setBalance(to.getBalance().add(r.getAmount()));
        record(from, r.getAmount(), TransactionType.TRANSFER_OUT, "Transfer to " + to.getAccountNumber());
        record(to, r.getAmount(), TransactionType.TRANSFER_IN, "Transfer from " + from.getAccountNumber());
        accounts.save(from);
        accounts.save(to);
    }

    public List<BankTransaction> history(String email) {
        return txs.findByAccountCustomerUserEmailOrderByTimestampDesc(email);
    }

    private void active(Account a) {
        if (a.getStatus() != AccountStatus.ACTIVE)
            throw new BankingException("Account is not active", HttpStatus.BAD_REQUEST);
    }

    private void record(Account a, BigDecimal amount, TransactionType type, String desc) {
        BankTransaction t = new BankTransaction();
        t.setAccount(a);
        t.setAmount(amount);
        t.setType(type);
        t.setDescription(desc);
        txs.save(t);
    }
}
