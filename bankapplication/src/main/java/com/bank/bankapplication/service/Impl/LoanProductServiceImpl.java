
package com.bank.bankapplication.service.Impl;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import com.bank.bankapplication.dto.Response.LoanProductResponse;
import com.bank.bankapplication.entity.LoanProduct;
import com.bank.bankapplication.entity.LoanProductStatus;
import com.bank.bankapplication.exception.ResourceNotFoundException;
import com.bank.bankapplication.repository.LoanProductRepository;
import com.bank.bankapplication.service.LoanProductService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bank.bankapplication.exception.LoanProductCodeAlreadyExistsException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanProductServiceImpl implements LoanProductService {

    private final LoanProductRepository loanProductRepository;

    // Creates a new loan product after checking product code uniqueness.
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LoanProductResponse createProduct(LoanProductRequest request) {

        String productCode = request.getProductCode().trim().toUpperCase();

        if (loanProductRepository.existsByProductCode(productCode)) {
            throw new LoanProductCodeAlreadyExistsException(
                    "Loan product code already exists: " + productCode
            );
        }

        LoanProduct loanProduct = LoanProduct.builder()
                .productCode(productCode)
                .productName(request.getProductName().trim())
                .description(request.getDescription())
                .minLoanAmount(request.getMinLoanAmount())
                .maxLoanAmount(request.getMaxLoanAmount())
                .minInterestRate(request.getMinInterestRate())
                .maxInterestRate(request.getMaxInterestRate())
                .interestRateType(request.getInterestRateType())
                .minTenureMonths(request.getMinTenureMonths())
                .maxTenureMonths(request.getMaxTenureMonths())
                .processingFeePercentage(request.getProcessingFeePercentage())
                .status(LoanProductStatus.ACTIVE)
                .build();

        LoanProduct savedProduct = loanProductRepository.save(loanProduct);

        return mapToResponse(savedProduct);
    }

    // Retrieves all available loan products.
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public List<LoanProductResponse> getAllProducts() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        List<LoanProduct> products;

        if (isAdmin) {
            products = loanProductRepository.findAll();
        } else {
            products = loanProductRepository.findAllByStatus(
                    LoanProductStatus.ACTIVE
            );
        }

        return products.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieves a loan product using its database ID.
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public LoanProductResponse getProductById(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        LoanProduct loanProduct;

        if (isAdmin) {
            loanProduct = findProductById(id);
        } else {
            loanProduct = loanProductRepository
                    .findByIdAndStatus(id, LoanProductStatus.ACTIVE)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Active loan product not found with ID: " + id
                            )
                    );
        }

        return mapToResponse(loanProduct);
    }

    // Updates the details of an existing loan product.
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LoanProductResponse updateProduct(
            Long id,
            LoanProductRequest request) {

        LoanProduct loanProduct = findProductById(id);

        String productCode = request.getProductCode().trim().toUpperCase();

        loanProductRepository.findByProductCode(productCode)
                .filter(existingProduct ->
                        !existingProduct.getId().equals(id))
                .ifPresent(existingProduct -> {
                    throw new LoanProductCodeAlreadyExistsException(
                            "Loan product code already exists: " + productCode
                    );
                });

        loanProduct.setProductCode(productCode);
        loanProduct.setProductName(request.getProductName().trim());
        loanProduct.setDescription(request.getDescription());
        loanProduct.setMinLoanAmount(request.getMinLoanAmount());
        loanProduct.setMaxLoanAmount(request.getMaxLoanAmount());
        loanProduct.setMinInterestRate(request.getMinInterestRate());
        loanProduct.setMaxInterestRate(request.getMaxInterestRate());
        loanProduct.setInterestRateType(request.getInterestRateType());
        loanProduct.setMinTenureMonths(request.getMinTenureMonths());
        loanProduct.setMaxTenureMonths(request.getMaxTenureMonths());
        loanProduct.setProcessingFeePercentage(
                request.getProcessingFeePercentage()
        );

        LoanProduct updatedProduct = loanProductRepository.save(loanProduct);

        return mapToResponse(updatedProduct);
    }

    // Activates or deactivates an existing loan product.
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LoanProductResponse updateProductStatus(
            Long id,
            LoanProductStatus status) {

        LoanProduct loanProduct = findProductById(id);

        loanProduct.setStatus(status);

        LoanProduct updatedProduct = loanProductRepository.save(loanProduct);

        return mapToResponse(updatedProduct);
    }

    private LoanProduct findProductById(Long id) {

        return loanProductRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Loan product not found with ID: " + id
                        )
                );
    }

    private LoanProductResponse mapToResponse(LoanProduct loanProduct) {

        return LoanProductResponse.builder()
                .id(loanProduct.getId())
                .productCode(loanProduct.getProductCode())
                .productName(loanProduct.getProductName())
                .description(loanProduct.getDescription())
                .minLoanAmount(loanProduct.getMinLoanAmount())
                .maxLoanAmount(loanProduct.getMaxLoanAmount())
                .minInterestRate(loanProduct.getMinInterestRate())
                .maxInterestRate(loanProduct.getMaxInterestRate())
                .interestRateType(loanProduct.getInterestRateType())
                .minTenureMonths(loanProduct.getMinTenureMonths())
                .maxTenureMonths(loanProduct.getMaxTenureMonths())
                .processingFeePercentage(
                        loanProduct.getProcessingFeePercentage()
                )
                .status(loanProduct.getStatus())
                .createdAt(loanProduct.getCreatedAt())
                .updatedAt(loanProduct.getUpdatedAt())
                .build();
    }
}
