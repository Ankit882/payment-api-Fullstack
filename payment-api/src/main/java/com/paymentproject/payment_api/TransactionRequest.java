package com.paymentproject.payment_api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

// This is the information we receive from the customer
public class TransactionRequest {

    // @JsonProperty tells Java how to read the JSON we receive
    @JsonProperty("sourceAccountId")
    private String sourceAccountId;

    @JsonProperty("destinationAccountId")
    private String destinationAccountId;

    @JsonProperty("amount")
    private BigDecimal amount;

    // GET methods
    public String getSourceAccountId() { 
        return sourceAccountId; 
    }

    public String getDestinationAccountId() { 
        return destinationAccountId; 
    }

    public BigDecimal getAmount() { 
        return amount; 
    }

    // SET methods
    public void setSourceAccountId(String sourceAccountId) { 
        this.sourceAccountId = sourceAccountId; 
    }

    public void setDestinationAccountId(String destinationAccountId) { 
        this.destinationAccountId = destinationAccountId; 
    }

    public void setAmount(BigDecimal amount) { 
        this.amount = amount; 
    }
}