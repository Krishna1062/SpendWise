package com.expensetracker.dto;

import com.expensetracker.enums.TransactionCategory;
import com.expensetracker.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequest {
    @NotNull @Positive
    public BigDecimal amount;

    @NotNull
    public TransactionType type;

    @NotNull
    public TransactionCategory category;

    @NotBlank
    public String description;

    @PastOrPresent @NotNull
    public LocalDate date;
}
