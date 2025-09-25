package com.ewallet.service.service;

import com.ewallet.service.dto.TransactionRequest;
import com.ewallet.service.dto.TransactionResponse;

public interface EWalletService {

    TransactionResponse credit(TransactionRequest payload);
    TransactionResponse debit(TransactionRequest payload);
}
