
package com.sprint.bank.service;

import com.sprint.bank.entity.CustomerProfile;
import com.sprint.bank.repository.CustomerProfileRepository;
import com.sprint.bank.exception.BankingException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerProfileRepository repo;

    @InjectMocks
    private CustomerService customerService;


    // 1. Get customer profile successfully
    @Test
    void testGetCustomerProfile() {

        CustomerProfile profile = new CustomerProfile();

        when(repo.findByUserEmail("customer@gmail.com"))
                .thenReturn(Optional.of(profile));

        CustomerProfile result =
                customerService.get("customer@gmail.com");

        assertNotNull(result);
        assertEquals(profile, result);

        verify(repo).findByUserEmail("customer@gmail.com");
    }


    // 2. Customer profile not found
    @Test
    void testGetProfileNotFound() {

        when(repo.findByUserEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        BankingException exception = assertThrows(
                BankingException.class,
                () -> customerService.get("unknown@gmail.com")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }


    // 3. Update customer profile successfully
    @Test
    void testUpdateCustomerProfile() {

        CustomerProfile profile = new CustomerProfile();

        when(repo.findByUserEmail("customer@gmail.com"))
                .thenReturn(Optional.of(profile));

        when(repo.save(profile)).thenReturn(profile);

        CustomerProfile result = customerService.update(
                "customer@gmail.com",
                "Vishwanath Patil",
                "9876543210",
                "Belagavi"
        );

        assertNotNull(result);
        assertEquals("Vishwanath Patil", result.getFullName());
        assertEquals("9876543210", result.getPhone());
        assertEquals("Belagavi", result.getAddress());

        verify(repo).save(profile);
    }


    // 4. Update profile when customer does not exist
    @Test
    void testUpdateProfileNotFound() {

        when(repo.findByUserEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BankingException.class,
                () -> customerService.update(
                        "unknown@gmail.com",
                        "Test User",
                        "9876543210",
                        "Belagavi"
                )
        );

        verify(repo, never()).save(any(CustomerProfile.class));
    }
}
