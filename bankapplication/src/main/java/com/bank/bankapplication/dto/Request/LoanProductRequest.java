
package com.bank.bankapplication.dto.Request;
import com.bank.bankapplication.validation.LoanProductValid;

import com.bank.bankapplication.entity.InterestRateType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@LoanProductValid
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanProductRequest {

    @NotBlank(message = "Product code is required")
    @Size(max = 30, message = "Product code cannot exceed 30 characters")
    @Pattern(
            regexp = "^[A-Z0-9_-]+$",
            message = "Product code must contain only uppercase letters, numbers, hyphens or underscores"
    )
    private String productCode;

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name cannot exceed 100 characters")
    private String productName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotNull(message = "Minimum loan amount is required")
    @DecimalMin(value = "0.01", message = "Minimum loan amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Minimum loan amount supports up to 13 integer digits and 2 decimal places")
    private BigDecimal minLoanAmount;

    @NotNull(message = "Maximum loan amount is required")
    @DecimalMin(value = "0.01", message = "Maximum loan amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Maximum loan amount supports up to 13 integer digits and 2 decimal places")
    private BigDecimal maxLoanAmount;

    @NotNull(message = "Minimum interest rate is required")
    @DecimalMin(value = "0.00", message = "Minimum interest rate cannot be negative")
    @DecimalMax(value = "100.00", message = "Minimum interest rate cannot exceed 100")
    @Digits(integer = 3, fraction = 2, message = "Minimum interest rate supports up to 3 integer digits and 2 decimal places")
    private BigDecimal minInterestRate;

    @NotNull(message = "Maximum interest rate is required")
    @DecimalMin(value = "0.00", message = "Maximum interest rate cannot be negative")
    @DecimalMax(value = "100.00", message = "Maximum interest rate cannot exceed 100")
    @Digits(integer = 3, fraction = 2, message = "Maximum interest rate supports up to 3 integer digits and 2 decimal places")
    private BigDecimal maxInterestRate;

    @NotNull(message = "Interest rate type is required")
    private InterestRateType interestRateType;

    @NotNull(message = "Minimum tenure is required")
    @Min(value = 1, message = "Minimum tenure must be at least 1 month")
    @Max(value = 600, message = "Minimum tenure cannot exceed 600 months")
    private Integer minTenureMonths;

    @NotNull(message = "Maximum tenure is required")
    @Min(value = 1, message = "Maximum tenure must be at least 1 month")
    @Max(value = 600, message = "Maximum tenure cannot exceed 600 months")
    private Integer maxTenureMonths;

    @NotNull(message = "Processing fee percentage is required")
    @DecimalMin(value = "0.00", message = "Processing fee cannot be negative")
    @DecimalMax(value = "100.00", message = "Processing fee cannot exceed 100")
    @Digits(integer = 3, fraction = 2, message = "Processing fee supports up to 3 integer digits and 2 decimal places")
    private BigDecimal processingFeePercentage;
}
