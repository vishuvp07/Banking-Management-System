
package com.sprint.bank.service;

import com.sprint.bank.entity.Account;
import com.sprint.bank.entity.AccountType;
import com.sprint.bank.entity.CustomerProfile;
import com.sprint.bank.dto.AccountRequest;
import com.sprint.bank.repository.AccountRepository;
import com.sprint.bank.repository.CustomerProfileRepository;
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
class AccountServiceTest {

    @Mock
    private AccountRepository accounts;

    @Mock
    private CustomerProfileRepository profiles;

    @InjectMocks
    private AccountService accountService;


    // 1. Successful account creation
    @Test
    void testSuccessfulAccountCreation() {

        CustomerProfile profile = mock(CustomerProfile.class);
        AccountRequest request = mock(AccountRequest.class);

        AccountType type = AccountType.values()[0];

        when(profiles.findByUserEmail("customer@gmail.com"))
                .thenReturn(Optional.of(profile));

        when(request.getType()).thenReturn(type);

        when(accounts.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.open(
                "customer@gmail.com", request
        );

        assertNotNull(result);
        assertNotNull(result.getAccountNumber());
        assertTrue(result.getAccountNumber().startsWith("DB"));
        assertEquals(type, result.getType());
        assertEquals(profile, result.getCustomer());

        verify(accounts).save(any(Account.class));
    }


    // 2. Customer profile not found
    @Test
    void testAccountCreationWithoutProfile() {

        AccountRequest request = mock(AccountRequest.class);

        when(profiles.findByUserEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        BankingException exception = assertThrows(
                BankingException.class,
                () -> accountService.open("unknown@gmail.com", request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        verify(accounts, never()).save(any(Account.class));
    }


    // 3. Get all customer accounts
    @Test
    void testGetMyAccounts() {

        List<Account> accountList = List.of(
                mock(Account.class),
                mock(Account.class)
        );

        when(accounts.findByCustomerUserEmail("customer@gmail.com"))
                .thenReturn(accountList);

        List<Account> result =
                accountService.mine("customer@gmail.com");

        assertEquals(2, result.size());

        verify(accounts).findByCustomerUserEmail("customer@gmail.com");
    }


    // 4. Get an owned account successfully
    @Test
    void testGetOwnedAccount() {

        Account account = mock(Account.class);

        when(account.getId()).thenReturn(1L);

        when(accounts.findByCustomerUserEmail("customer@gmail.com"))
                .thenReturn(List.of(account));

        Account result = accountService.owned(
                "customer@gmail.com", 1L
        );

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }


    // 5. Account not found for customer
    @Test
    void testOwnedAccountNotFound() {

        when(accounts.findByCustomerUserEmail("customer@gmail.com"))
                .thenReturn(List.of());

        BankingException exception = assertThrows(
                BankingException.class,
                () -> accountService.owned(
                        "customer@gmail.com", 99L
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}
