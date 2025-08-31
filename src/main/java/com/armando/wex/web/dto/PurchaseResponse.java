package com.armando.wex.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PurchaseResponse {
    private String id;
    private String description;
    private LocalDate transactionDate;
    private BigDecimal amountUsd;

    public PurchaseResponse(String id, String description, LocalDate transactionDate, BigDecimal amountUsd) {
        this.id = id;
        this.description = description;
        this.transactionDate = transactionDate;
        this.amountUsd = amountUsd;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public BigDecimal getAmountUsd() { return amountUsd; }
}
