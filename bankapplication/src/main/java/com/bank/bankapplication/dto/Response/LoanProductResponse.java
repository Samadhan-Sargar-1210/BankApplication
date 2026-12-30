
package com.bank.bankapplication.dto.Response;

import com.bank.bankapplication.entity.InterestRateType;
import com.bank.bankapplication.entity.LoanProductStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanProductResponse {

    private Long id;

    private String productCode;

    private String productName;

    private String description;

    private BigDecimal minLoanAmount;

    private BigDecimal maxLoanAmount;

    private BigDecimal minInterestRate;

    private BigDecimal maxInterestRate;

    private InterestRateType interestRateType;

    private Integer minTenureMonths;

    private Integer maxTenureMonths;

    private BigDecimal processingFeePercentage;

    private LoanProductStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
