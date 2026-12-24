package com.expensetracker.dto;

import com.expensetracker.enums.TransactionCategory;
import com.expensetracker.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponse {
    private Long id;

    private BigDecimal amount;

    private TransactionType type;

    private TransactionCategory category;

    private String description;

    private LocalDate date;

    private LocalDateTime timestamp;

    public TransactionResponse(Long id, BigDecimal amount, TransactionType type, TransactionCategory category, String description, LocalDate date, LocalDateTime timestamp) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.date = date;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
