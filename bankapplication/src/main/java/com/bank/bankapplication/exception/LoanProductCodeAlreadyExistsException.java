package com.bank.bankapplication.exception;

public class LoanProductCodeAlreadyExistsException extends RuntimeException {

    public LoanProductCodeAlreadyExistsException(String message) {
        super(message);
    }
}