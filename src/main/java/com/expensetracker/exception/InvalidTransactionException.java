package com.expensetracker.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;

public class InvalidTransactionException extends RuntimeException{
    public InvalidTransactionException(String message){
        super(message);
    }

}
