package com.sprint.bank.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String accountNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerProfile customer;
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<BankTransaction> transactions = new ArrayList<>();
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String v) {
        accountNumber = v;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType v) {
        type = v;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal v) {
        balance = v;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus v) {
        status = v;
    }

    public CustomerProfile getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerProfile v) {
        customer = v;
    }

    public List<BankTransaction> getTransactions() {
        return transactions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
