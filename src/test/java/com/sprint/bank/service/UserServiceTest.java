package com.sprint.bank.service;

import com.sprint.bank.dto.RegisterRequest;
import com.sprint.bank.entity.User;
import com.sprint.bank.entity.Role;
import com.sprint.bank.repository.UserRepository;
import com.sprint.bank.repository.CustomerProfileRepository;
import com.sprint.bank.exception.BankingException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private CustomerProfileRepository profiles;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private UserService userService;


    // 1. Successful user registration
    @Test
    void testSuccessfulRegistration() {

        RegisterRequest request = mock(RegisterRequest.class);

        when(request.getEmail()).thenReturn("customer@gmail.com");
        when(request.getPassword()).thenReturn("password123");
        when(request.getFullName()).thenReturn("Test Customer");
        when(request.getPhone()).thenReturn("9876543210");
        when(request.getAddress()).thenReturn("Belagavi");

        when(users.existsByEmail("customer@gmail.com"))
                .thenReturn(false);

        when(encoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(users.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(request);

        assertNotNull(result);
        assertEquals("customer@gmail.com", result.getEmail());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals(Role.CUSTOMER, result.getRole());

        verify(users).save(any(User.class));
        verify(encoder).encode("password123");
    }


    // 2. Email is converted to lowercase
    @Test
    void testEmailConvertedToLowercase() {

        RegisterRequest request = mock(RegisterRequest.class);

        when(request.getEmail()).thenReturn("CUSTOMER@GMAIL.COM");
        when(request.getPassword()).thenReturn("password123");
        when(request.getFullName()).thenReturn("Test Customer");
        when(request.getPhone()).thenReturn("9876543210");
        when(request.getAddress()).thenReturn("Belagavi");

        when(users.existsByEmail("CUSTOMER@GMAIL.COM"))
                .thenReturn(false);

        when(encoder.encode("password123"))
                .thenReturn("encodedPassword");

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        userService.register(request);

        verify(users).save(captor.capture());

        assertEquals(
                "customer@gmail.com",
                captor.getValue().getEmail()
        );
    }


    // 3. Duplicate email registration is rejected
    @Test
    void testDuplicateEmailRegistration() {

        RegisterRequest request = mock(RegisterRequest.class);

        when(request.getEmail()).thenReturn("customer@gmail.com");

        when(users.existsByEmail("customer@gmail.com"))
                .thenReturn(true);

        BankingException exception = assertThrows(
                BankingException.class,
                () -> userService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        verify(users, never()).save(any(User.class));
        verify(encoder, never()).encode(anyString());
    }
}
