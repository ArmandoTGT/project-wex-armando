package com.armando.wex.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreatePurchaseRequest {
    @NotBlank
    @Size(max = 50)
    private String description;

    @NotNull
    private LocalDate transactionDate;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    private BigDecimal amountUsd;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public BigDecimal getAmountUsd() { return amountUsd; }
    public void setAmountUsd(BigDecimal amountUsd) { this.amountUsd = amountUsd; }
}
