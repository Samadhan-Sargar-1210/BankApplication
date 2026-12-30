
package com.bank.bankapplication.repository;

import com.bank.bankapplication.entity.LoanProduct;
import com.bank.bankapplication.entity.LoanProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanProductRepository extends JpaRepository<LoanProduct, Long> {

    Optional<LoanProduct> findByProductCode(String productCode);

    boolean existsByProductCode(String productCode);

    List<LoanProduct> findAllByStatus(LoanProductStatus status);

    Optional<LoanProduct> findByIdAndStatus(
            Long id,
            LoanProductStatus status
    );
}
