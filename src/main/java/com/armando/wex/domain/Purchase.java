package com.armando.wex.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "purchases")
public class Purchase {

    @Id
    @Column(length = 36)
    private String id;

    @Column(length = 50, nullable = false)
    private String description;

    @Column(nullable = false, name = "transaction_date")
    private LocalDate transactionDate;

    @Column(nullable = false, precision = 19, scale = 2, name = "amount_usd")
    private BigDecimal amountUsd;

    public Purchase() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public BigDecimal getAmountUsd() { return amountUsd; }
    public void setAmountUsd(BigDecimal amountUsd) { this.amountUsd = amountUsd; }
}
