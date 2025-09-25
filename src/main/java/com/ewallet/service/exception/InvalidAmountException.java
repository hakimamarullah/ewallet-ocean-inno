package com.ewallet.service.exception;

public class InvalidAmountException extends TransactionException {

    public InvalidAmountException() {
        super("Invalid amount");
        this.httpCode = 400;
    }
}
