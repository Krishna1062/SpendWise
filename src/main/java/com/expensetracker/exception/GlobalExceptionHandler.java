package com.expensetracker.exception;

import com.expensetracker.dto.ErrorResponse;
import com.expensetracker.model.Transaction;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ErrorResponse> buildErrorResponse(Exception e, HttpStatus httpStatus, HttpServletRequest req){
        String path = req.getRequestURI();
        String message = e.getMessage();
        int statusCode = httpStatus.value();
        String reason = httpStatus.getReasonPhrase();
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), statusCode, reason, message,
                path);
        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponse>  handleTransactionNotFoundException(TransactionNotFoundException e, HttpServletRequest req){
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;
        return buildErrorResponse(e, httpStatus, req);
    }

    @ExceptionHandler(InvalidTransactionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTransactionException(InvalidTransactionException e, HttpServletRequest req){
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        return buildErrorResponse(e, httpStatus, req);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientBalanceException(InsufficientBalanceException e, HttpServletRequest req){
        HttpStatus httpStatus = HttpStatus.CONFLICT;
        return buildErrorResponse(e, httpStatus, req);
    }
}
