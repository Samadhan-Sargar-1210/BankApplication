
package com.bank.bankapplication.controller;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import com.bank.bankapplication.dto.Response.LoanProductResponse;
import com.bank.bankapplication.entity.LoanProductStatus;
import com.bank.bankapplication.service.LoanProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loan-products")
@RequiredArgsConstructor
public class LoanProductController {

    private final LoanProductService loanProductService;

    // Creates a new loan product.
    @PostMapping
    public ResponseEntity<LoanProductResponse> createProduct(
            @Valid @RequestBody LoanProductRequest request) {

        LoanProductResponse response =
                loanProductService.createProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Retrieves all loan products.
    @GetMapping
    public ResponseEntity<List<LoanProductResponse>> getAllProducts() {

        return ResponseEntity.ok(
                loanProductService.getAllProducts()
        );
    }

    // Retrieves a loan product by its ID.
    @GetMapping("/{id}")
    public ResponseEntity<LoanProductResponse> getProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                loanProductService.getProductById(id)
        );
    }

    // Updates an existing loan product.
    @PutMapping("/{id}")
    public ResponseEntity<LoanProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody LoanProductRequest request) {

        return ResponseEntity.ok(
                loanProductService.updateProduct(id, request)
        );
    }

    // Activates or deactivates a loan product.
    @PatchMapping("/{id}/status")
    public ResponseEntity<LoanProductResponse> updateProductStatus(
            @PathVariable Long id,
            @RequestParam LoanProductStatus status) {

        return ResponseEntity.ok(
                loanProductService.updateProductStatus(id, status)
        );
    }
}
