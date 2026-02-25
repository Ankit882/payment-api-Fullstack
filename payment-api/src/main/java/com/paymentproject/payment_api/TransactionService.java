package com.paymentproject.payment_api;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

// This is the BRAIN of our application
// It makes all the decisions about payments
@Service
public class TransactionService {

    // This is our simple "database" for now
    // It stores all transactions in memory
    // Key = idempotency key, Value = transaction
    private Map<String, Transaction> transactionStore = new HashMap<>();

    // This is our simple account balances
    // Key = account ID, Value = balance
    private Map<String, Double> accountBalances = new HashMap<>();

    // When the service starts set up some test accounts
    public TransactionService() {
        // Account A starts with £1000
        accountBalances.put("ACC001", 1000.00);
        // Account B starts with £500
        accountBalances.put("ACC002", 500.00);
    }

    // This method handles a payment request
    public Transaction initiate(
            String idempotencyKey,
            TransactionRequest request) {

        // CHECK 1 — Have we seen this payment before?
        // If yes return the same result — don't charge twice!
        if (transactionStore.containsKey(idempotencyKey)) {
            System.out.println("Duplicate payment detected! Returning existing transaction.");
            return transactionStore.get(idempotencyKey);
        }

        // CREATE a new pending transaction
        Transaction tx = Transaction.pending(
            idempotencyKey,
            request.getAmount(),
            request.getSourceAccountId(),
            request.getDestinationAccountId()
        );

        // CHECK 2 — Does the source account exist?
        if (!accountBalances.containsKey(request.getSourceAccountId())) {
            tx.setStatus("FAILED");
            System.out.println("Account not found: " + request.getSourceAccountId());
            transactionStore.put(idempotencyKey, tx);
            return tx;
        }

        // CHECK 3 — Does the account have enough money?
        double currentBalance = accountBalances.get(request.getSourceAccountId());
        double paymentAmount = request.getAmount().doubleValue();

        if (currentBalance < paymentAmount) {
            tx.setStatus("FAILED");
            System.out.println("Insufficient funds! Balance: " + currentBalance);
            transactionStore.put(idempotencyKey, tx);
            return tx;
        }

        // ALL CHECKS PASSED — Move the money!
        // Take money from source account
        accountBalances.put(
            request.getSourceAccountId(),
            currentBalance - paymentAmount
        );

        // Add money to destination account
        double destinationBalance = accountBalances.getOrDefault(
            request.getDestinationAccountId(), 0.00
        );
        accountBalances.put(
            request.getDestinationAccountId(),
            destinationBalance + paymentAmount
        );

        // Mark payment as SETTLED
        tx.setStatus("SETTLED");
        tx.setSettledAt(Instant.now());

        // Save to our store
        transactionStore.put(idempotencyKey, tx);

        System.out.println("Payment settled! " 
            + request.getSourceAccountId() 
            + " paid £" + paymentAmount 
            + " to " + request.getDestinationAccountId());

        return tx;
    }

    // Get a transaction by its ID
    public Transaction findById(String idempotencyKey) {
        return transactionStore.get(idempotencyKey);
    }

    // Check an account balance
    public double getBalance(String accountId) {
        return accountBalances.getOrDefault(accountId, 0.00);
    }
}