package com.paymentproject.payment_api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// This class represents ONE payment
// Like a form that holds all payment details
public class Transaction {

    // Unique ID for this payment
    private UUID transactionId;

    // Unique stamp to prevent duplicates
    private String idempotencyKey;

    // How much money is being sent
    private BigDecimal amount;

    // Which account is sending money
    private String sourceAccountId;

    // Which account is receiving money
    private String destinationAccountId;

    // What is the status - PENDING, SETTLED, FAILED
    private String status;

    // When was this payment created
    private Instant createdAt;

    // When was this payment completed
    private Instant settledAt;

    // This creates a new PENDING payment
    public static Transaction pending(
            String idempotencyKey,
            BigDecimal amount,
            String sourceAccountId,
            String destinationAccountId) {

        Transaction tx = new Transaction();
        tx.transactionId = UUID.randomUUID();
        tx.idempotencyKey = idempotencyKey;
        tx.amount = amount;
        tx.sourceAccountId = sourceAccountId;
        tx.destinationAccountId = destinationAccountId;
        tx.status = "PENDING";
        tx.createdAt = Instant.now();
        return tx;
    }

    // GET methods so other classes can read these values
    public UUID getTransactionId() { return transactionId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public BigDecimal getAmount() { return amount; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSettledAt() { return settledAt; }

    // SET methods so other classes can change these values
    public void setStatus(String status) { this.status = status; }
    public void setSettledAt(Instant settledAt) { this.settledAt = settledAt; }
}