package com.armando.wex.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ConvertedPurchaseResponse {
    private String id;
    private String description;
    private LocalDate transactionDate;
    private BigDecimal amountUsd;
    private String targetCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal convertedAmount;

    public ConvertedPurchaseResponse(String id, String description, LocalDate transactionDate,
                                     BigDecimal amountUsd, String targetCurrency,
                                     BigDecimal exchangeRate, BigDecimal convertedAmount) {
        this.id = id;
        this.description = description;
        this.transactionDate = transactionDate;
        this.amountUsd = amountUsd;
        this.targetCurrency = targetCurrency;
        this.exchangeRate = exchangeRate;
        this.convertedAmount = convertedAmount;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public BigDecimal getAmountUsd() { return amountUsd; }
    public String getTargetCurrency() { return targetCurrency; }
    public BigDecimal getExchangeRate() { return exchangeRate; }
    public BigDecimal getConvertedAmount() { return convertedAmount; }
}
