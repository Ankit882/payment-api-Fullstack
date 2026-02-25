package com.paymentproject.payment_api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// This is the DOOR of our application
// It receives payment requests from outside
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    // We need the brain to process payments
    private final TransactionService transactionService;

    // Spring automatically gives us the service
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // This method receives a NEW payment request
    // POST means someone is SENDING us data
    @PostMapping
    public ResponseEntity<TransactionResponse> initiate(
            @RequestHeader(value = "Idempotency-Key", required = false, defaultValue = "default-key") String idempotencyKey,
            @RequestBody TransactionRequest request) {

        // Pass the request to the brain
        Transaction tx = transactionService.initiate(
            idempotencyKey, 
            request
        );

        // Send back the result
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(TransactionResponse.from(tx));
    }

    // This method checks a payment status
    // GET means someone is ASKING for information
    @GetMapping("/{idempotencyKey}")
    public ResponseEntity<TransactionResponse> getStatus(
            @PathVariable String idempotencyKey) {

        Transaction tx = transactionService.findById(idempotencyKey);

        // If payment not found send back 404
        if (tx == null) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .build();
        }

        return ResponseEntity.ok(
            TransactionResponse.from(tx)
        );
    }

    // This method checks an account balance
    @GetMapping("/balance/{accountId}")
    public ResponseEntity<String> getBalance(
            @PathVariable String accountId) {

        double balance = transactionService.getBalance(accountId);
        return ResponseEntity.ok(
            "Account: " + accountId + " | Balance: £" + balance
        );
    }
}