
package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import com.bank.bankapplication.dto.Response.LoanProductResponse;
import com.bank.bankapplication.entity.LoanProductStatus;

import java.util.List;

public interface LoanProductService {

    LoanProductResponse createProduct(LoanProductRequest request);

    List<LoanProductResponse> getAllProducts();

    LoanProductResponse getProductById(Long id);

    LoanProductResponse updateProduct(Long id, LoanProductRequest request);

    LoanProductResponse updateProductStatus(Long id, LoanProductStatus status);
}
