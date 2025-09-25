package com.ewallet.service.exception;

public class AccountNotFoundException extends TransactionException{

    public AccountNotFoundException() {
        super("Account not found");
        this.httpCode = 404;
    }
}
