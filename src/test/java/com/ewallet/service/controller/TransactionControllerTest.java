package com.ewallet.service.controller;

import com.ewallet.service.constants.TrxStatus;
import com.ewallet.service.dto.TransactionRequest;
import com.ewallet.service.model.User;
import com.ewallet.service.repository.TransactionRepository;
import com.ewallet.service.repository.UserRepository;
import com.ewallet.service.service.EWalletService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@Slf4j
@AutoConfigureMockMvc
@SpringBootTest
@ActiveProfiles("test")
class TransactionControllerTest {

    @Autowired
    private EWalletService eWalletService;



    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Test concurrent credit operations:
     * - 100 threads running simultaneously
     * - Each thread performs 100 credit transactions
     * - Each transaction amount is 1000
     * - Expected final balance: 100 * 100 * 1000 = 10,000,000
     */
    @Test
    void testConcurrentCreditOperations() throws InterruptedException {
        log.info("Starting concurrent credit operations test");

        // Test parameters
        final int numberOfThreads = 100;
        final int transactionsPerThread = 100;
        final BigDecimal transactionAmount = new BigDecimal("1000");
        final BigDecimal expectedFinalBalance = BigDecimal.valueOf(numberOfThreads * transactionsPerThread * transactionAmount.longValue()); // 100 * 100 * 1000

        // Create user with initial balance of 0
        User user = new User();
        user.setBalance(BigDecimal.ZERO);
        userRepository.saveAndFlush(user);

        log.info("Created user {} with initial balance: {}", user.getId(), user.getBalance());

        // Thread pool for concurrent execution
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);

        // Counters for monitoring
        final AtomicInteger successfulTransactions = new AtomicInteger(0);
        final AtomicInteger failedTransactions = new AtomicInteger(0);
        final AtomicLong totalExecutionTime = new AtomicLong(0);

        // Submit tasks to thread pool
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;

            long finalUserId = user.getId();
            executorService.submit(() -> {
                long threadStartTime = System.currentTimeMillis();

                try {
                    log.debug("Thread {} starting {} credit transactions", threadId, transactionsPerThread);

                    for (int j = 0; j < transactionsPerThread; j++) {
                        try {
                            TransactionRequest request = new TransactionRequest();
                            request.setUserId(finalUserId);
                            request.setAmount(transactionAmount);

                             var response = eWalletService.credit(request);

                            if (TrxStatus.SUCCESS.equals(response.getStatus())) {
                                successfulTransactions.incrementAndGet();
                                log.debug("Thread {} - Transaction {} successful. New balance: {}",
                                        threadId, j, response.getNewBalance());
                            } else {
                                failedTransactions.incrementAndGet();
                                log.warn("Thread {} - Transaction {} failed with status: {}",
                                        threadId, j, response.getStatus());
                            }

                        } catch (Exception e) {
                            failedTransactions.incrementAndGet();
                            log.error("Thread {} - Transaction {} failed with exception", threadId, j, e);
                        }
                    }

                    long threadExecutionTime = System.currentTimeMillis() - threadStartTime;
                    totalExecutionTime.addAndGet(threadExecutionTime);

                    log.info("Thread {} completed in {} ms", threadId, threadExecutionTime);

                } finally {
                    latch.countDown();
                }
            });
        }

        // Wait for all threads to complete (with timeout)
        boolean completed = latch.await(10, TimeUnit.MINUTES);

        if (!completed) {
            log.error("Test timed out - not all threads completed within 5 minutes");
            fail("Test timed out");
        }

        executorService.shutdown();

        // Verify results
        log.info("All threads completed. Verifying results...");

        // Get final user balance
        User finalUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found after test"));

        BigDecimal finalBalance = finalUser.getBalance();

        // Log test results
        log.info("=== CONCURRENT CREDIT TEST RESULTS ===");
        log.info("Total threads: {}", numberOfThreads);
        log.info("Transactions per thread: {}", transactionsPerThread);
        log.info("Transaction amount: {}", transactionAmount);
        log.info("Expected total transactions: {}", numberOfThreads * transactionsPerThread);
        log.info("Successful transactions: {}", successfulTransactions.get());
        log.info("Failed transactions: {}", failedTransactions.get());
        log.info("Expected final balance: {}", expectedFinalBalance);
        log.info("Actual final balance: {}", finalBalance);
        log.info("Average execution time per thread: {} ms",
                totalExecutionTime.get() / numberOfThreads);

        // Verify transaction count
        int expectedTotalTransactions = numberOfThreads * transactionsPerThread;
        int actualTotalTransactions = successfulTransactions.get() + failedTransactions.get();

        assertEquals(expectedTotalTransactions, actualTotalTransactions,
                "Total transaction count should match expected");

        // Verify all transactions succeeded
        assertEquals(expectedTotalTransactions, successfulTransactions.get(),
                "All transactions should succeed");

        assertEquals(0, failedTransactions.get(),
                "No transactions should fail");

        // Verify final balance is correct
        assertEquals(0, expectedFinalBalance.compareTo(finalBalance),
                "Final balance should equal expected amount: " + expectedFinalBalance);



        log.info("=== TEST PASSED ===");
        log.info("Concurrent credit operations completed successfully with correct final balance");
    }
}


