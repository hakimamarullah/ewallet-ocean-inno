package com.ewallet.service.service.impl;

import com.ewallet.service.constants.TrxStatus;
import com.ewallet.service.constants.TrxType;
import com.ewallet.service.dto.TransactionRequest;
import com.ewallet.service.dto.TransactionResponse;
import com.ewallet.service.exception.AccountNotFoundException;
import com.ewallet.service.exception.InsufficientBalanceException;
import com.ewallet.service.exception.InvalidAmountException;
import com.ewallet.service.model.Transaction;
import com.ewallet.service.repository.TransactionRepository;
import com.ewallet.service.repository.UserRepository;
import com.ewallet.service.service.EWalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class EWalletSvc implements EWalletService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    @Modifying
    @Override
    public TransactionResponse credit(TransactionRequest payload) {
        if (Objects.isNull(payload.getAmount()) || payload.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException();
        }

        var user = userRepository.findByIdForUpdate(payload.getUserId())
                .orElseThrow(AccountNotFoundException::new);

        log.info("CREDIT -> Account: {}, Previous Balance: {}", user.getId(), user.getBalance());
        user.setBalance(user.getBalance().add(payload.getAmount()));

        var transaction = Transaction.builder()
                .amount(payload.getAmount())
                .type(TrxType.CREDIT)
                .createdAt(Instant.now())
                .user(user)
                .build();

        userRepository.save(user);
        transactionRepository.save(transaction);

        log.info("CREDIT -> Account: {}, New Balance: {}", user.getId(), user.getBalance());

        return TransactionResponse.builder()
                .status(TrxStatus.SUCCESS)
                .httpCode(200)
                .transactionId(transaction.getId())
                .newBalance(user.getBalance())
                .build();

    }

    @Transactional
    @Modifying
    @Override
    public TransactionResponse debit(TransactionRequest payload) {
        if (Objects.isNull(payload.getAmount()) || payload.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException();
        }

        var user = userRepository.findByIdForUpdate(payload.getUserId())
                .orElseThrow(AccountNotFoundException::new);

        var availableBalance = user.getBalance();
        log.info("DEBIT -> Account: {}, Available Balance: {}", user.getId(), user.getBalance());

        if (availableBalance.compareTo(payload.getAmount()) < 0) {
            throw new InsufficientBalanceException();
        }

        var newBalance = user.getBalance().subtract(payload.getAmount());
        user.setBalance(newBalance);

        var transaction = Transaction.builder()
                .amount(payload.getAmount())
                .createdAt(Instant.now())
                .type(TrxType.DEBIT)
                .user(user)
                .build();

        userRepository.save(user);
        transactionRepository.save(transaction);

        log.info("DEBIT -> Account: {}, New Balance: {}", user.getId(), user.getBalance());

        return TransactionResponse.builder()
                .status(TrxStatus.SUCCESS)
                .transactionId(transaction.getId())
                .httpCode(200)
                .newBalance(user.getBalance())
                .build();
    }
}
