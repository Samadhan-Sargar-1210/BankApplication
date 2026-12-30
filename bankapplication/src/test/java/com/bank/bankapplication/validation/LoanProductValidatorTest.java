
package com.bank.bankapplication.validation;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanProductValidatorTest {

    private LoanProductValidator validator;

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;

    @BeforeEach
    void setUp() {
        validator = new LoanProductValidator();
    }

    @Test
    void shouldReturnTrueWhenRequestIsNull() {

        boolean result = validator.isValid(null, context);

        assertTrue(result);
        verifyNoInteractions(context);
    }

    @Test
    void shouldReturnTrueWhenAllConfigurationsAreValid() {

        LoanProductRequest request = LoanProductRequest.builder()
                .minLoanAmount(new BigDecimal("10000"))
                .maxLoanAmount(new BigDecimal("500000"))
                .minInterestRate(new BigDecimal("5.00"))
                .maxInterestRate(new BigDecimal("15.00"))
                .minTenureMonths(12)
                .maxTenureMonths(60)
                .build();

        boolean result = validator.isValid(request, context);

        assertTrue(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void shouldReturnTrueWhenMinimumAndMaximumValuesAreEqual() {

        LoanProductRequest request = LoanProductRequest.builder()
                .minLoanAmount(new BigDecimal("10000"))
                .maxLoanAmount(new BigDecimal("10000"))
                .minInterestRate(new BigDecimal("10.00"))
                .maxInterestRate(new BigDecimal("10.00"))
                .minTenureMonths(12)
                .maxTenureMonths(12)
                .build();

        boolean result = validator.isValid(request, context);

        assertTrue(result);
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void shouldReturnFalseWhenMinimumLoanAmountExceedsMaximum() {

        mockViolationChain();
        LoanProductRequest request = LoanProductRequest.builder()
                .minLoanAmount(new BigDecimal("500000"))
                .maxLoanAmount(new BigDecimal("100000"))
                .build();

        boolean result = validator.isValid(request, context);

        assertFalse(result);

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum loan amount cannot exceed maximum loan amount"
        );
        verify(violationBuilder).addPropertyNode("minLoanAmount");
        verify(nodeBuilder).addConstraintViolation();
    }

    @Test
    void shouldReturnFalseWhenMinimumInterestRateExceedsMaximum() {

        mockViolationChain();
        LoanProductRequest request = LoanProductRequest.builder()
                .minInterestRate(new BigDecimal("15.00"))
                .maxInterestRate(new BigDecimal("10.00"))
                .build();

        boolean result = validator.isValid(request, context);

        assertFalse(result);

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum interest rate cannot exceed maximum interest rate"
        );
        verify(violationBuilder).addPropertyNode("minInterestRate");
        verify(nodeBuilder).addConstraintViolation();
    }

    @Test
    void shouldReturnFalseWhenMinimumTenureExceedsMaximum() {

        mockViolationChain();
        LoanProductRequest request = LoanProductRequest.builder()
                .minTenureMonths(60)
                .maxTenureMonths(12)
                .build();

        boolean result = validator.isValid(request, context);

        assertFalse(result);

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum tenure cannot exceed maximum tenure"
        );
        verify(violationBuilder).addPropertyNode("minTenureMonths");
        verify(nodeBuilder).addConstraintViolation();
    }

    @Test
    void shouldReturnFalseWhenMultipleConfigurationsAreInvalid() {

        mockViolationChain();
        LoanProductRequest request = LoanProductRequest.builder()
                .minLoanAmount(new BigDecimal("500000"))
                .maxLoanAmount(new BigDecimal("100000"))
                .minInterestRate(new BigDecimal("15.00"))
                .maxInterestRate(new BigDecimal("10.00"))
                .minTenureMonths(60)
                .maxTenureMonths(12)
                .build();

        boolean result = validator.isValid(request, context);

        assertFalse(result);

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum loan amount cannot exceed maximum loan amount"
        );

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum interest rate cannot exceed maximum interest rate"
        );

        verify(context).buildConstraintViolationWithTemplate(
                "Minimum tenure cannot exceed maximum tenure"
        );

        verify(violationBuilder).addPropertyNode("minLoanAmount");
        verify(violationBuilder).addPropertyNode("minInterestRate");
        verify(violationBuilder).addPropertyNode("minTenureMonths");

        verify(nodeBuilder, times(3)).addConstraintViolation();
    }

    @Test
    void shouldReturnTrueWhenSomeConfigurationValuesAreNull() {

        LoanProductRequest request = LoanProductRequest.builder()
                .minLoanAmount(new BigDecimal("500000"))
                .maxLoanAmount(null)
                .minInterestRate(null)
                .maxInterestRate(new BigDecimal("10.00"))
                .minTenureMonths(60)
                .maxTenureMonths(null)
                .build();

        boolean result = validator.isValid(request, context);

        assertTrue(result);
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    private void mockViolationChain() {

        when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(violationBuilder);

        when(violationBuilder.addPropertyNode(anyString()))
                .thenReturn(nodeBuilder);

        when(nodeBuilder.addConstraintViolation())
                .thenReturn(context);
    }
}
