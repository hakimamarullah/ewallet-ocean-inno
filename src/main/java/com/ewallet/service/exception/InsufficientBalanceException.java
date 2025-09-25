package com.ewallet.service.exception;

public class InsufficientBalanceException extends TransactionException {

    public InsufficientBalanceException() {
        super("Insufficient funds");
        this.httpCode = 400;
    }
}
