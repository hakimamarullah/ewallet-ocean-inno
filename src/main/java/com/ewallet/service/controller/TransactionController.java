package com.ewallet.service.controller;

import com.ewallet.service.constants.TrxStatus;
import com.ewallet.service.dto.TransactionRequest;
import com.ewallet.service.dto.TransactionResponse;
import com.ewallet.service.exception.TransactionException;
import com.ewallet.service.service.EWalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final EWalletService eWalletService;

    @PostMapping(value = "/credit", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> credit(@RequestBody TransactionRequest payload) {
        var response = eWalletService.credit(payload);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getHttpCode()));
    }

    @PostMapping(value = "/debit", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> debit(@RequestBody TransactionRequest payload) {
        var response = eWalletService.debit(payload);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getHttpCode()));
    }

    @ExceptionHandler(TransactionException.class)
    public ResponseEntity<TransactionResponse> handleTransactionException(TransactionException ex) {
        var response = TransactionResponse.builder()
                .status(TrxStatus.ERROR)
                .message(ex.getMessage())
                .httpCode(ex.getHttpCode())
                .build();

        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getHttpCode()));
    }
}
