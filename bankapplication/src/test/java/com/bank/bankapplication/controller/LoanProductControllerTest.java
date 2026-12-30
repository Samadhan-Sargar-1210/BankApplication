
package com.bank.bankapplication.controller;

import com.bank.bankapplication.config.JwtAuthenticationFilter;
import com.bank.bankapplication.config.JwtService;
import com.bank.bankapplication.config.SecurityConfig;
import com.bank.bankapplication.dto.Request.LoanProductRequest;
import com.bank.bankapplication.dto.Response.LoanProductResponse;
import com.bank.bankapplication.entity.InterestRateType;
import com.bank.bankapplication.entity.LoanProductStatus;
import com.bank.bankapplication.exception.GlobalExceptionHandler;
import com.bank.bankapplication.exception.LoanProductCodeAlreadyExistsException;
import com.bank.bankapplication.exception.ResourceNotFoundException;
import com.bank.bankapplication.service.LoanProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanProductController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class
})
class LoanProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanProductService loanProductService;

    @MockitoBean
    private JwtService jwtService;

    private final String validRequest = """
            {
                "productCode": "PERSONAL_LOAN",
                "productName": "Personal Loan",
                "description": "Personal loan for individual customers",
                "minLoanAmount": 10000.00,
                "maxLoanAmount": 500000.00,
                "minInterestRate": 8.50,
                "maxInterestRate": 15.00,
                "interestRateType": "FIXED",
                "minTenureMonths": 12,
                "maxTenureMonths": 60,
                "processingFeePercentage": 2.00
            }
            """;

    private LoanProductResponse getProductResponse() {

        return LoanProductResponse.builder()
                .id(1L)
                .productCode("PERSONAL_LOAN")
                .productName("Personal Loan")
                .description("Personal loan for individual customers")
                .minLoanAmount(new BigDecimal("10000.00"))
                .maxLoanAmount(new BigDecimal("500000.00"))
                .minInterestRate(new BigDecimal("8.50"))
                .maxInterestRate(new BigDecimal("15.00"))
                .interestRateType(InterestRateType.FIXED)
                .minTenureMonths(12)
                .maxTenureMonths(60)
                .processingFeePercentage(new BigDecimal("2.00"))
                .status(LoanProductStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // --------------------------------------------------
    // CREATE PRODUCT TEST CASES
    // --------------------------------------------------

    // Tests successful loan product creation and HTTP 201 response.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void createProduct_ShouldReturn201_WhenRequestIsValid() throws Exception {

        when(loanProductService.createProduct(any(LoanProductRequest.class)))
                .thenReturn(getProductResponse());

        mockMvc.perform(post("/api/loan-products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productCode").value("PERSONAL_LOAN"))
                .andExpect(jsonPath("$.productName").value("Personal Loan"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(loanProductService)
                .createProduct(any(LoanProductRequest.class));
    }

    // Tests validation failure when product code contains lowercase characters.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void createProduct_ShouldReturn400_WhenProductCodeIsInvalid() throws Exception {

        String invalidRequest =
                validRequest.replace("PERSONAL_LOAN", "personal_loan");

        mockMvc.perform(post("/api/loan-products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());

        verify(loanProductService, never())
                .createProduct(any(LoanProductRequest.class));
    }

    // Tests duplicate product code and HTTP 409 response.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void createProduct_ShouldReturn409_WhenProductCodeAlreadyExists()
            throws Exception {

        when(loanProductService.createProduct(any(LoanProductRequest.class)))
                .thenThrow(new LoanProductCodeAlreadyExistsException(
                        "Loan product code already exists: PERSONAL_LOAN"
                ));

        mockMvc.perform(post("/api/loan-products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Loan product code already exists: PERSONAL_LOAN"));

        verify(loanProductService)
                .createProduct(any(LoanProductRequest.class));
    }

    // --------------------------------------------------
    // GET ALL PRODUCTS TEST CASES
    // --------------------------------------------------

    // Tests successful retrieval of all loan products.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void getAllProducts_ShouldReturn200_WhenProductsExist() throws Exception {

        when(loanProductService.getAllProducts())
                .thenReturn(List.of(getProductResponse()));

        mockMvc.perform(get("/api/loan-products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].productCode")
                        .value("PERSONAL_LOAN"));

        verify(loanProductService).getAllProducts();
    }

    // Tests empty list response when no products exist.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void getAllProducts_ShouldReturn200_WhenNoProductsExist() throws Exception {

        when(loanProductService.getAllProducts())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/loan-products"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(loanProductService).getAllProducts();
    }

    // --------------------------------------------------
    // GET PRODUCT BY ID TEST CASES
    // --------------------------------------------------

    // Tests successful retrieval of a loan product by ID.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void getProductById_ShouldReturn200_WhenProductExists() throws Exception {

        when(loanProductService.getProductById(1L))
                .thenReturn(getProductResponse());

        mockMvc.perform(get("/api/loan-products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productCode")
                        .value("PERSONAL_LOAN"))
                .andExpect(jsonPath("$.productName")
                        .value("Personal Loan"));

        verify(loanProductService).getProductById(1L);
    }

    // Tests HTTP 404 when the requested loan product does not exist.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void getProductById_ShouldReturn404_WhenProductDoesNotExist()
            throws Exception {

        when(loanProductService.getProductById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Loan product not found with ID: 99"
                ));

        mockMvc.perform(get("/api/loan-products/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Loan product not found with ID: 99"));

        verify(loanProductService).getProductById(99L);
    }

    // --------------------------------------------------
    // UPDATE PRODUCT TEST CASES
    // --------------------------------------------------

    // Tests successful loan product update.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProduct_ShouldReturn200_WhenRequestIsValid() throws Exception {

        LoanProductResponse updatedResponse = getProductResponse();
        updatedResponse.setProductName("Updated Personal Loan");
        updatedResponse.setMaxLoanAmount(new BigDecimal("800000.00"));

        when(loanProductService.updateProduct(
                eq(1L), any(LoanProductRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/loan-products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName")
                        .value("Updated Personal Loan"))
                .andExpect(jsonPath("$.maxLoanAmount")
                        .value(800000.00));

        verify(loanProductService)
                .updateProduct(eq(1L), any(LoanProductRequest.class));
    }

    // Tests validation failure when required fields are missing.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProduct_ShouldReturn400_WhenRequiredFieldsAreMissing()
            throws Exception {

        String incompleteRequest = """
                {
                    "productCode": "PERSONAL_LOAN",
                    "productName": "Personal Loan"
                }
                """;

        mockMvc.perform(put("/api/loan-products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incompleteRequest))
                .andExpect(status().isBadRequest());

        verify(loanProductService, never())
                .updateProduct(anyLong(), any(LoanProductRequest.class));
    }

    // Tests HTTP 404 when attempting to update a missing product.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProduct_ShouldReturn404_WhenProductDoesNotExist()
            throws Exception {

        when(loanProductService.updateProduct(
                eq(99L), any(LoanProductRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Loan product not found with ID: 99"
                ));

        mockMvc.perform(put("/api/loan-products/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Loan product not found with ID: 99"));

        verify(loanProductService)
                .updateProduct(eq(99L), any(LoanProductRequest.class));
    }

    // Tests HTTP 409 when updating with a duplicate product code.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProduct_ShouldReturn409_WhenProductCodeAlreadyExists()
            throws Exception {

        when(loanProductService.updateProduct(
                eq(1L), any(LoanProductRequest.class)))
                .thenThrow(new LoanProductCodeAlreadyExistsException(
                        "Loan product code already exists: PERSONAL_LOAN"
                ));

        mockMvc.perform(put("/api/loan-products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Loan product code already exists: PERSONAL_LOAN"));

        verify(loanProductService)
                .updateProduct(eq(1L), any(LoanProductRequest.class));
    }

    // --------------------------------------------------
    // UPDATE PRODUCT STATUS TEST CASES
    // --------------------------------------------------

    // Tests successful product deactivation.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProductStatus_ShouldReturn200_WhenProductIsDeactivated()
            throws Exception {

        LoanProductResponse inactiveResponse = getProductResponse();
        inactiveResponse.setStatus(LoanProductStatus.INACTIVE);

        when(loanProductService.updateProductStatus(
                1L, LoanProductStatus.INACTIVE))
                .thenReturn(inactiveResponse);

        mockMvc.perform(patch("/api/loan-products/{id}/status", 1L)
                        .param("status", "INACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(loanProductService)
                .updateProductStatus(1L, LoanProductStatus.INACTIVE);
    }

    // Tests successful product activation.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProductStatus_ShouldReturn200_WhenProductIsActivated()
            throws Exception {

        when(loanProductService.updateProductStatus(
                1L, LoanProductStatus.ACTIVE))
                .thenReturn(getProductResponse());

        mockMvc.perform(patch("/api/loan-products/{id}/status", 1L)
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(loanProductService)
                .updateProductStatus(1L, LoanProductStatus.ACTIVE);
    }

    // Tests HTTP 404 when the product to update does not exist.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProductStatus_ShouldReturn404_WhenProductDoesNotExist()
            throws Exception {

        when(loanProductService.updateProductStatus(
                99L, LoanProductStatus.INACTIVE))
                .thenThrow(new ResourceNotFoundException(
                        "Loan product not found with ID: 99"
                ));

        mockMvc.perform(patch("/api/loan-products/{id}/status", 99L)
                        .param("status", "INACTIVE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Loan product not found with ID: 99"));

        verify(loanProductService)
                .updateProductStatus(99L, LoanProductStatus.INACTIVE);
    }

    // Tests HTTP 400 when an invalid status value is supplied.
    @Test
    @WithMockUser(username = "admin@gmail.com")
    void updateProductStatus_ShouldReturn400_WhenStatusIsInvalid()
            throws Exception {

        mockMvc.perform(patch("/api/loan-products/{id}/status", 1L)
                        .param("status", "PENDING"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(loanProductService);
    }

    // --------------------------------------------------
    // AUTHENTICATION TEST CASES
    // --------------------------------------------------

    // Tests that unauthenticated requests are rejected.
    @Test
    void getAllProducts_ShouldReturn401_WhenUserIsNotAuthenticated()
            throws Exception {

        mockMvc.perform(get("/api/loan-products"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(loanProductService);
    }
}
