
package com.sprint.bank.service;

import com.sprint.bank.dto.MoneyRequest;
import com.sprint.bank.dto.TransferRequest;
import com.sprint.bank.entity.Account;
import com.sprint.bank.entity.AccountStatus;
import com.sprint.bank.entity.BankTransaction;
import com.sprint.bank.entity.TransactionType;
import com.sprint.bank.repository.AccountRepository;
import com.sprint.bank.repository.TransactionRepository;
import com.sprint.bank.exception.BankingException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.sprint.bank.entity.CustomerProfile;
import com.sprint.bank.entity.User;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountService accountService;

    @Mock
    private AccountRepository accounts;

    @Mock
    private TransactionRepository txs;

    @InjectMocks
    private TransactionService transactionService;


    // 1. Successful Deposit
    @Test
    void testSuccessfulDeposit() {

        Account account = new Account();
        account.setBalance(new BigDecimal("5000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountService.owned("customer@gmail.com", 1L))
                .thenReturn(account);

        when(accounts.save(account)).thenReturn(account);

        MoneyRequest request = new MoneyRequest();
        request.setAmount(new BigDecimal("2000.00"));
        request.setDescription("Test deposit");

        Account result = transactionService.deposit(
                "customer@gmail.com", 1L, request
        );

        assertEquals(0,
                new BigDecimal("7000.00").compareTo(result.getBalance()));

        verify(accounts).save(account);
        verify(txs).save(any(BankTransaction.class));
    }


    // 2. Successful Withdrawal
    @Test
    void testSuccessfulWithdrawal() {

        Account account = new Account();
        account.setBalance(new BigDecimal("5000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountService.owned("customer@gmail.com", 1L))
                .thenReturn(account);

        when(accounts.save(account)).thenReturn(account);

        MoneyRequest request = new MoneyRequest();
        request.setAmount(new BigDecimal("2000.00"));
        request.setDescription("Test withdrawal");

        Account result = transactionService.withdraw(
                "customer@gmail.com", 1L, request
        );

        assertEquals(0,
                new BigDecimal("3000.00").compareTo(result.getBalance()));

        verify(accounts).save(account);
        verify(txs).save(any(BankTransaction.class));
    }


    // 3. Insufficient Balance
    @Test
    void testInsufficientBalance() {

        Account account = new Account();
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountService.owned("customer@gmail.com", 1L))
                .thenReturn(account);

        MoneyRequest request = new MoneyRequest();
        request.setAmount(new BigDecimal("2000.00"));

        BankingException exception = assertThrows(
                BankingException.class,
                () -> transactionService.withdraw(
                        "customer@gmail.com", 1L, request
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(accounts, never()).save(any(Account.class));
    }


    // 4. Deposit into Inactive Account
    @Test
    void testDepositIntoInactiveAccount() {

        Account account = new Account();
        account.setBalance(new BigDecimal("5000.00"));
        account.setStatus(AccountStatus.FROZEN);

        when(accountService.owned("customer@gmail.com", 1L))
                .thenReturn(account);

        MoneyRequest request = new MoneyRequest();
        request.setAmount(new BigDecimal("1000.00"));

        assertThrows(
                BankingException.class,
                () -> transactionService.deposit(
                        "customer@gmail.com", 1L, request
                )
        );

        verify(accounts, never()).save(any(Account.class));
    }


    // 5. Withdrawal from Inactive Account
    @Test
    void testWithdrawalFromInactiveAccount() {

        Account account = new Account();
        account.setBalance(new BigDecimal("5000.00"));
        account.setStatus(AccountStatus.FROZEN);

        when(accountService.owned("customer@gmail.com", 1L))
                .thenReturn(account);

        MoneyRequest request = new MoneyRequest();
        request.setAmount(new BigDecimal("1000.00"));

        assertThrows(
                BankingException.class,
                () -> transactionService.withdraw(
                        "customer@gmail.com", 1L, request
                )
        );

        verify(accounts, never()).save(any(Account.class));
    }


    // 6. Successful Transfer
    @Test
    void testSuccessfulTransfer() {

        Account from = mock(Account.class);
        Account to = mock(Account.class);

        CustomerProfile profile = mock(CustomerProfile.class);
        User user = mock(User.class);

        when(accounts.findByAccountNumber("111111"))
                .thenReturn(Optional.of(from));

        when(accounts.findByAccountNumber("222222"))
                .thenReturn(Optional.of(to));

        // Configure customer ownership
        when(from.getCustomer()).thenReturn(profile);
        when(profile.getUser()).thenReturn(user);
        when(user.getEmail()).thenReturn("customer@gmail.com");

        // Configure account balances
        when(from.getBalance())
                .thenReturn(new BigDecimal("5000.00"));

        when(to.getBalance())
                .thenReturn(new BigDecimal("1000.00"));

        // Configure account status
        when(from.getStatus()).thenReturn(AccountStatus.ACTIVE);
        when(to.getStatus()).thenReturn(AccountStatus.ACTIVE);

        when(from.getId()).thenReturn(1L);
        when(to.getId()).thenReturn(2L);

        TransferRequest request = new TransferRequest();
        request.setFromAccount("111111");
        request.setToAccount("222222");
        request.setAmount(new BigDecimal("2000.00"));

        transactionService.transfer("customer@gmail.com", request);

        verify(from).setBalance(new BigDecimal("3000.00"));
        verify(to).setBalance(new BigDecimal("3000.00"));

        verify(accounts).save(from);
        verify(accounts).save(to);

        verify(txs, times(2)).save(any(BankTransaction.class));
    }


    // 7. Transaction History
    @Test
    void testTransactionHistory() {

        List<BankTransaction> transactions =
                List.of(new BankTransaction(), new BankTransaction());

        when(txs.findByAccountCustomerUserEmailOrderByTimestampDesc(
                "customer@gmail.com"
        )).thenReturn(transactions);

        List<BankTransaction> result =
                transactionService.history("customer@gmail.com");

        assertEquals(2, result.size());

        verify(txs).findByAccountCustomerUserEmailOrderByTimestampDesc(
                "customer@gmail.com"
        );
    }
}
