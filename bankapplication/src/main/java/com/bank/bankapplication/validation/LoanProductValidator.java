
package com.bank.bankapplication.validation;

import com.bank.bankapplication.dto.Request.LoanProductRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LoanProductValidator
        implements ConstraintValidator<LoanProductValid, LoanProductRequest> {

    @Override
    public boolean isValid(
            LoanProductRequest request,
            ConstraintValidatorContext context) {

        if (request == null) {
            return true;
        }

        boolean valid = true;

        context.disableDefaultConstraintViolation();

        if (request.getMinLoanAmount() != null
                && request.getMaxLoanAmount() != null
                && request.getMinLoanAmount()
                .compareTo(request.getMaxLoanAmount()) > 0) {

            addViolation(context, "minLoanAmount",
                    "Minimum loan amount cannot exceed maximum loan amount");
            valid = false;
        }

        if (request.getMinInterestRate() != null
                && request.getMaxInterestRate() != null
                && request.getMinInterestRate()
                .compareTo(request.getMaxInterestRate()) > 0) {

            addViolation(context, "minInterestRate",
                    "Minimum interest rate cannot exceed maximum interest rate");
            valid = false;
        }

        if (request.getMinTenureMonths() != null
                && request.getMaxTenureMonths() != null
                && request.getMinTenureMonths()
                > request.getMaxTenureMonths()) {

            addViolation(context, "minTenureMonths",
                    "Minimum tenure cannot exceed maximum tenure");
            valid = false;
        }

        return valid;
    }

    private void addViolation(
            ConstraintValidatorContext context,
            String field,
            String message) {

        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
