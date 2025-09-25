package com.ewallet.service.service.impl;

import com.ewallet.service.constants.TrxStatus;
import com.ewallet.service.dto.TransactionRequest;
import com.ewallet.service.dto.TransactionResponse;
import com.ewallet.service.exception.AccountNotFoundException;
import com.ewallet.service.exception.InsufficientBalanceException;
import com.ewallet.service.exception.InvalidAmountException;
import com.ewallet.service.model.Transaction;
import com.ewallet.service.model.User;
import com.ewallet.service.repository.TransactionRepository;
import com.ewallet.service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EWalletSvcTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private EWalletSvc eWalletSvc;

    private User user;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setBalance(BigDecimal.valueOf(100));
    }

    // ---------- CREDIT TESTS ----------

    @Test
    void givenValidCreditRequest_whenCredit_thenReturnSuccessResponse() {
        // given
        TransactionRequest request = new TransactionRequest();
        request.setUserId(1L);
        request.setAmount(BigDecimal.valueOf(50));


        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction trx = invocation.getArgument(0);
            trx.setId(10L);
            return trx;
        });

        // when
        TransactionResponse response = eWalletSvc.credit(request);

        // then
        assertEquals(TrxStatus.SUCCESS, response.getStatus());
        assertEquals(BigDecimal.valueOf(150), response.getNewBalance());
        assertEquals(10L, response.getTransactionId());
        assertEquals(200, response.getHttpCode());

        verify(userRepository).save(user);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void givenInvalidAmount_whenCredit_thenThrowInvalidAmountException() {
        TransactionRequest request = new TransactionRequest();
        request.setUserId(1L);
        request.setAmount(BigDecimal.ZERO);

        assertThrows(InvalidAmountException.class, () -> eWalletSvc.credit(request));
    }

    @Test
    void givenUserNotFound_whenCredit_thenThrowAccountNotFoundException() {
        TransactionRequest request = new TransactionRequest();
        request.setUserId(99L);
        request.setAmount(BigDecimal.TEN);

        when(userRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(AccountNotFoundException.class, () -> eWalletSvc.credit(request));
        assertEquals(404, ex.getHttpCode());
    }

    // ---------- DEBIT TESTS ----------

    @Test
    void givenValidDebitRequest_whenDebit_thenReturnSuccessResponse() {
        // given
        TransactionRequest request = new TransactionRequest();
        request.setUserId(1L);
        request.setAmount(BigDecimal.valueOf(40));


        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction trx = invocation.getArgument(0);
            trx.setId(20L);
            return trx;
        });

        // when
        TransactionResponse response = eWalletSvc.debit(request);

        // then
        assertEquals(TrxStatus.SUCCESS, response.getStatus());
        assertEquals(BigDecimal.valueOf(60), response.getNewBalance());
        assertEquals(20L, response.getTransactionId());
        assertEquals(200, response.getHttpCode());
        verify(userRepository).save(user);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void givenInvalidAmount_whenDebit_thenThrowInvalidAmountException() {
        TransactionRequest request = new TransactionRequest();
        request.setUserId(1L);
        request.setAmount(BigDecimal.valueOf(-1));

        var ex = assertThrows(InvalidAmountException.class, () -> eWalletSvc.debit(request));
        assertEquals(400, ex.getHttpCode());
    }

    @Test
    void givenUserNotFound_whenDebit_thenThrowAccountNotFoundException() {
        TransactionRequest request = new TransactionRequest();
        request.setUserId(99L);
        request.setAmount(BigDecimal.TEN);

        when(userRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(AccountNotFoundException.class, () -> eWalletSvc.debit(request));
        assertEquals(404, ex.getHttpCode());
    }

    @Test
    void givenInsufficientBalance_whenDebit_thenThrowInsufficientBalanceException() {
        TransactionRequest request = new TransactionRequest();
        request.setUserId(1L);
        request.setAmount(BigDecimal.valueOf(200));

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user));

        var ex = assertThrows(InsufficientBalanceException.class, () -> eWalletSvc.debit(request));
        assertEquals(400, ex.getHttpCode());
    }
}
