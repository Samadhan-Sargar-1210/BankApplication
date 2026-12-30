
package com.bank.bankapplication.security;

import com.bank.bankapplication.config.JwtAuthenticationFilter;
import com.bank.bankapplication.config.JwtService;
import com.bank.bankapplication.config.SecurityConfig;
import com.bank.bankapplication.controller.AuthenticationController;
import com.bank.bankapplication.controller.BankAccountController;
import com.bank.bankapplication.dto.Response.BankAccountResponse;
import com.bank.bankapplication.dto.Response.LoginResponse;
import com.bank.bankapplication.service.AuthenticationService;
import com.bank.bankapplication.service.BankAccountService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthenticationController.class,
        BankAccountController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=integration-test-secret-key-at-least-32-characters",
        "app.jwt.expiration-ms=3600000"
})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private BankAccountService bankAccountService;

    private static final String EMAIL = "john@example.com";

    @Test
    @DisplayName("Should allow customer registration without JWT")
    void register_WithoutToken() throws Exception {

        when(authenticationService.register(any()))
                .thenReturn("User registered successfully");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john@example.com",
                                  "mobileNumber": "9876543210",
                                  "password": "Password@123"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should allow customer login without JWT")
    void login_WithoutToken() throws Exception {

        LoginResponse loginResponse = LoginResponse.builder()
                .message("Login successful")
                .userId(1L)
                .email(EMAIL)
                .role("ROLE_CUSTOMER")
                .token("mock-token")
                .build();

        when(authenticationService.login(any()))
                .thenReturn(loginResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "john@example.com",
                                  "password": "Password@123"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should reject protected API request without JWT")
    @WithAnonymousUser
    void createAccount_WithoutToken() throws Exception {

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountType": "SAVINGS",
                                  "initialDeposit": 5000
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should reject protected API request with invalid JWT")
    void createAccount_InvalidToken() throws Exception {

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountType": "SAVINGS",
                                  "initialDeposit": 5000
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow protected API request with valid JWT")
    void createAccount_ValidToken() throws Exception {

        String token = jwtService.generateToken(
                EMAIL,
                "ROLE_CUSTOMER"
        );

        BankAccountResponse accountResponse =
                BankAccountResponse.builder()
                        .message("Bank account created successfully")
                        .accountId(1L)
                        .accountNumber("100012345678")
                        .accountType("SAVINGS")
                        .balance(new BigDecimal("5000.00"))
                        .status("ACTIVE")
                        .createdAt(LocalDateTime.now())
                        .build();

        when(bankAccountService.createAccount(
                any(),
                eq(EMAIL)
        )).thenReturn(accountResponse);

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountType": "SAVINGS",
                                  "initialDeposit": 5000
                                }
                                """))
                .andExpect(status().isCreated());
    }
}
