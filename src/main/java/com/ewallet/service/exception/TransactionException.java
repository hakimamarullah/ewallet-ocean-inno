package com.ewallet.service.exception;

import lombok.Getter;

public class TransactionException extends RuntimeException {

    @Getter
    protected int httpCode = 500;

    public TransactionException(String message) {
        super(message);
    }
}
