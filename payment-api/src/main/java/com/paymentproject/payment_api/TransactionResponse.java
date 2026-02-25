package com.paymentproject.payment_api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// This is what we send back to the customer
// after their payment is processed
public class TransactionResponse {

    // The unique ID of their payment
    private UUID transactionId;

    // How much was sent
    private BigDecimal amount;

    // Who sent it
    private String sourceAccountId;

    // Who received it
    private String destinationAccountId;

    // Was it SETTLED or FAILED
    private String status;

    // When was it created
    private Instant createdAt;

    // When was it completed
    private Instant settledAt;

    // This builds a response from a Transaction object
    // Takes all the details from the payment
    // and puts them in the response
    public static TransactionResponse from(Transaction tx) {
        TransactionResponse response = new TransactionResponse();
        response.transactionId = tx.getTransactionId();
        response.amount = tx.getAmount();
        response.sourceAccountId = tx.getSourceAccountId();
        response.destinationAccountId = tx.getDestinationAccountId();
        response.status = tx.getStatus();
        response.createdAt = tx.getCreatedAt();
        response.settledAt = tx.getSettledAt();
        return response;
    }

    // GET methods so other classes can read these values
    public UUID getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSettledAt() { return settledAt; }
}