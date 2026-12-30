
package com.bank.bankapplication.service.Impl;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import com.bank.bankapplication.dto.Response.LoanProductResponse;
import com.bank.bankapplication.entity.InterestRateType;
import com.bank.bankapplication.entity.LoanProduct;
import com.bank.bankapplication.entity.LoanProductStatus;
import com.bank.bankapplication.exception.LoanProductCodeAlreadyExistsException;
import com.bank.bankapplication.exception.ResourceNotFoundException;
import com.bank.bankapplication.repository.LoanProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanProductServiceImplTest {

    @Mock
    private LoanProductRepository loanProductRepository;

    @InjectMocks
    private LoanProductServiceImpl loanProductService;

    private LoanProductRequest request;
    private LoanProduct loanProduct;

    @BeforeEach
    void setUp() {

        request = LoanProductRequest.builder()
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
                .build();

        loanProduct = LoanProduct.builder()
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
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String role) {

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "admin@bank.com",
                        null,
                        List.of(new SimpleGrantedAuthority(role))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    // --------------------------------------------------
    // CREATE PRODUCT TEST CASES
    // --------------------------------------------------

    @Test
    void createProduct_ShouldCreateLoanProductSuccessfully() {

        when(loanProductRepository.existsByProductCode("PERSONAL_LOAN"))
                .thenReturn(false);

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> {
                    LoanProduct saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        LoanProductResponse response =
                loanProductService.createProduct(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("PERSONAL_LOAN", response.getProductCode());
        assertEquals("Personal Loan", response.getProductName());
        assertEquals(LoanProductStatus.ACTIVE, response.getStatus());

        verify(loanProductRepository)
                .existsByProductCode("PERSONAL_LOAN");

        verify(loanProductRepository)
                .save(any(LoanProduct.class));
    }

    @Test
    void createProduct_ShouldNormalizeProductCodeAndName() {

        request.setProductCode("  personal_loan  ");
        request.setProductName("  Personal Loan  ");

        when(loanProductRepository.existsByProductCode("PERSONAL_LOAN"))
                .thenReturn(false);

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanProductResponse response =
                loanProductService.createProduct(request);

        assertEquals("PERSONAL_LOAN", response.getProductCode());
        assertEquals("Personal Loan", response.getProductName());
    }

    @Test
    void createProduct_ShouldThrowExceptionWhenProductCodeAlreadyExists() {

        when(loanProductRepository.existsByProductCode("PERSONAL_LOAN"))
                .thenReturn(true);

        assertThrows(
                LoanProductCodeAlreadyExistsException.class,
                () -> loanProductService.createProduct(request)
        );

        verify(loanProductRepository, never())
                .save(any(LoanProduct.class));
    }

    // --------------------------------------------------
    // GET ALL PRODUCTS TEST CASES
    // --------------------------------------------------

    @Test
    void getAllProducts_ShouldReturnAllProductsForAdmin() {

        authenticateAs("ROLE_ADMIN");

        LoanProduct inactiveProduct = LoanProduct.builder()
                .id(2L)
                .productCode("HOME_LOAN")
                .productName("Home Loan")
                .status(LoanProductStatus.INACTIVE)
                .build();

        when(loanProductRepository.findAll())
                .thenReturn(List.of(loanProduct, inactiveProduct));

        List<LoanProductResponse> response =
                loanProductService.getAllProducts();

        assertEquals(2, response.size());

        verify(loanProductRepository).findAll();

        verify(loanProductRepository, never())
                .findAllByStatus(any(LoanProductStatus.class));
    }

    @Test
    void getAllProducts_ShouldReturnOnlyActiveProductsForCustomer() {

        authenticateAs("ROLE_CUSTOMER");

        when(loanProductRepository.findAllByStatus(LoanProductStatus.ACTIVE))
                .thenReturn(List.of(loanProduct));

        List<LoanProductResponse> response =
                loanProductService.getAllProducts();

        assertEquals(1, response.size());
        assertEquals(LoanProductStatus.ACTIVE, response.get(0).getStatus());

        verify(loanProductRepository)
                .findAllByStatus(LoanProductStatus.ACTIVE);

        verify(loanProductRepository, never()).findAll();
    }

    @Test
    void getAllProducts_ShouldReturnEmptyListWhenNoActiveProductsExist() {

        authenticateAs("ROLE_CUSTOMER");

        when(loanProductRepository.findAllByStatus(LoanProductStatus.ACTIVE))
                .thenReturn(List.of());

        List<LoanProductResponse> response =
                loanProductService.getAllProducts();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    // --------------------------------------------------
    // GET PRODUCT BY ID TEST CASES
    // --------------------------------------------------

    @Test
    void getProductById_ShouldReturnProductForAdmin() {

        authenticateAs("ROLE_ADMIN");

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        LoanProductResponse response =
                loanProductService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("PERSONAL_LOAN", response.getProductCode());

        verify(loanProductRepository).findById(1L);
    }

    @Test
    void getProductById_ShouldReturnActiveProductForCustomer() {

        authenticateAs("ROLE_CUSTOMER");

        when(loanProductRepository.findByIdAndStatus(
                1L, LoanProductStatus.ACTIVE))
                .thenReturn(Optional.of(loanProduct));

        LoanProductResponse response =
                loanProductService.getProductById(1L);

        assertNotNull(response);
        assertEquals(LoanProductStatus.ACTIVE, response.getStatus());

        verify(loanProductRepository)
                .findByIdAndStatus(1L, LoanProductStatus.ACTIVE);
    }

    @Test
    void getProductById_ShouldThrowExceptionForInactiveProductAndCustomer() {

        authenticateAs("ROLE_CUSTOMER");

        when(loanProductRepository.findByIdAndStatus(
                2L, LoanProductStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> loanProductService.getProductById(2L)
        );
    }

    @Test
    void getProductById_ShouldThrowExceptionWhenProductDoesNotExistForAdmin() {

        authenticateAs("ROLE_ADMIN");

        when(loanProductRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> loanProductService.getProductById(99L)
        );
    }

    // --------------------------------------------------
    // UPDATE PRODUCT TEST CASES
    // --------------------------------------------------

    @Test
    void updateProduct_ShouldUpdateProductSuccessfully() {

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.findByProductCode("PERSONAL_LOAN"))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        request.setProductName("Updated Personal Loan");
        request.setMaxLoanAmount(new BigDecimal("800000.00"));

        LoanProductResponse response =
                loanProductService.updateProduct(1L, request);

        assertEquals("Updated Personal Loan", response.getProductName());
        assertEquals(
                new BigDecimal("800000.00"),
                response.getMaxLoanAmount()
        );

        verify(loanProductRepository).save(loanProduct);
    }

    @Test
    void updateProduct_ShouldThrowExceptionWhenProductDoesNotExist() {

        when(loanProductRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> loanProductService.updateProduct(99L, request)
        );

        verify(loanProductRepository, never())
                .save(any(LoanProduct.class));
    }

    @Test
    void updateProduct_ShouldThrowExceptionWhenCodeBelongsToAnotherProduct() {

        LoanProduct anotherProduct = LoanProduct.builder()
                .id(2L)
                .productCode("HOME_LOAN")
                .productName("Home Loan")
                .build();

        request.setProductCode("HOME_LOAN");

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.findByProductCode("HOME_LOAN"))
                .thenReturn(Optional.of(anotherProduct));

        assertThrows(
                LoanProductCodeAlreadyExistsException.class,
                () -> loanProductService.updateProduct(1L, request)
        );

        verify(loanProductRepository, never())
                .save(any(LoanProduct.class));
    }

    @Test
    void updateProduct_ShouldAllowExistingProductCodeForSameProduct() {

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.findByProductCode("PERSONAL_LOAN"))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanProductResponse response =
                loanProductService.updateProduct(1L, request);

        assertEquals("PERSONAL_LOAN", response.getProductCode());

        verify(loanProductRepository).save(loanProduct);
    }

    // --------------------------------------------------
    // UPDATE PRODUCT STATUS TEST CASES
    // --------------------------------------------------

    @Test
    void updateProductStatus_ShouldDeactivateProductSuccessfully() {

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanProductResponse response =
                loanProductService.updateProductStatus(
                        1L, LoanProductStatus.INACTIVE
                );

        assertEquals(LoanProductStatus.INACTIVE, response.getStatus());

        verify(loanProductRepository).save(loanProduct);
    }

    @Test
    void updateProductStatus_ShouldActivateProductSuccessfully() {

        loanProduct.setStatus(LoanProductStatus.INACTIVE);

        when(loanProductRepository.findById(1L))
                .thenReturn(Optional.of(loanProduct));

        when(loanProductRepository.save(any(LoanProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanProductResponse response =
                loanProductService.updateProductStatus(
                        1L, LoanProductStatus.ACTIVE
                );

        assertEquals(LoanProductStatus.ACTIVE, response.getStatus());
    }

    @Test
    void updateProductStatus_ShouldThrowExceptionWhenProductDoesNotExist() {

        when(loanProductRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> loanProductService.updateProductStatus(
                        99L, LoanProductStatus.INACTIVE
                )
        );

        verify(loanProductRepository, never())
                .save(any(LoanProduct.class));
    }
}
