
package com.bank.bankapplication.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LoanProductValidator.class)
@Documented
public @interface LoanProductValid {

    String message() default "Invalid loan product configuration";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
