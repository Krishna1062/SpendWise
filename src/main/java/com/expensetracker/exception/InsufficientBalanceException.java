package com.expensetracker.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException{
    public InsufficientBalanceException(String message){
        super(message);
    }
}
