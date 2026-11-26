
package com.sprint.bank.service;

import com.sprint.bank.entity.*;
import com.sprint.bank.repository.*;
import com.sprint.bank.exception.BankingException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private AccountRepository accounts;

    @Mock
    private TransactionRepository txs;

    @InjectMocks
    private AdminService adminService;


    // 1. Get only customer users
    @Test
    void testGetCustomers() {

        User customer = mock(User.class);
        User admin = mock(User.class);

        when(customer.getRole()).thenReturn(Role.CUSTOMER);
        when(admin.getRole()).thenReturn(Role.ADMIN);

        when(users.findAll()).thenReturn(List.of(customer, admin));

        List<User> result = adminService.customers();

        assertEquals(1, result.size());
        assertEquals(Role.CUSTOMER, result.get(0).getRole());
    }


    // 2. Get all accounts
    @Test
    void testGetAllAccounts() {

        List<Account> accountList = List.of(
                mock(Account.class),
                mock(Account.class)
        );

        when(accounts.findAll()).thenReturn(accountList);

        List<Account> result = adminService.accounts();

        assertEquals(2, result.size());

        verify(accounts).findAll();
    }


    // 3. Filter transactions by type
    @Test
    void testFilterTransactionsByType() {

        BankTransaction deposit = mock(BankTransaction.class);
        BankTransaction withdrawal = mock(BankTransaction.class);

        when(deposit.getType()).thenReturn(TransactionType.DEPOSIT);
        when(withdrawal.getType()).thenReturn(TransactionType.WITHDRAW);

        when(txs.findAllByOrderByTimestampDesc())
                .thenReturn(List.of(deposit, withdrawal));

        List<BankTransaction> result =
                adminService.filter("DEPOSIT", null, null);

        assertEquals(1, result.size());
        assertEquals(TransactionType.DEPOSIT, result.get(0).getType());
    }


    // 4. Get all transactions without filters
    @Test
    void testGetAllTransactionsWithoutFilters() {

        List<BankTransaction> transactions = List.of(
                mock(BankTransaction.class),
                mock(BankTransaction.class)
        );

        when(txs.findAllByOrderByTimestampDesc())
                .thenReturn(transactions);

        List<BankTransaction> result =
                adminService.filter(null, null, null);

        assertEquals(2, result.size());
    }


    // 5. Update account status successfully
    @Test
    void testUpdateAccountStatus() {

        Account account = new Account();
        AccountStatus newStatus = AccountStatus.values()[0];

        when(accounts.findById(1L))
                .thenReturn(Optional.of(account));

        when(accounts.save(account)).thenReturn(account);

        Account result = adminService.status(1L, newStatus);

        assertNotNull(result);
        assertEquals(newStatus, result.getStatus());

        verify(accounts).save(account);
    }


    // 6. Account not found
    @Test
    void testUpdateStatusWhenAccountNotFound() {

        when(accounts.findById(99L))
                .thenReturn(Optional.empty());

        BankingException exception = assertThrows(
                BankingException.class,
                () -> adminService.status(
                        99L, AccountStatus.values()[0]
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(accounts, never()).save(any(Account.class));
    }
}
