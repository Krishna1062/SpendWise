package com.expensetracker.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.expensetracker.enums.TransactionType;
import com.expensetracker.enums.TransactionCategory;


public class Transaction {
    private Long id;
    private BigDecimal amount;

    private TransactionType type;
    private TransactionCategory category;
    private String description;
    private LocalDate date;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Transaction(BigDecimal amount, String description, LocalDate date,
                       TransactionType type, TransactionCategory category) {
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.category = category;
    }

    public Transaction() {}

    public void setId(Long id) {
        this.id = id;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public void setCategory(TransactionCategory category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "createdAt=" + createdAt +
                ", date=" + date +
                ", description='" + description + '\'' +
                ", category=" + category +
                ", type=" + type +
                ", amount=" + amount +
                ", id=" + id +
                '}';
    }
}
