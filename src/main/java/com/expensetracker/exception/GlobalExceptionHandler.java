package com.expensetracker.exception;

import com.expensetracker.dto.ErrorResponse;
import com.expensetracker.model.Transaction;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ErrorResponse> buildErrorResponse(Exception e, HttpStatus httpStatus,
                                                             HttpServletRequest req) {
        String message = e.getMessage();
        Map<String, String> validationErrors = new HashMap<>();
        return buildErrorResponse(message, httpStatus, req, validationErrors);
    }
    private ResponseEntity<ErrorResponse> buildErrorResponse(String message, HttpStatus httpStatus, HttpServletRequest req, Map<String, String> validationErrors){
        String path = req.getRequestURI();
        int statusCode = httpStatus.value();
        String reason = httpStatus.getReasonPhrase();
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), statusCode, reason, message,
                path, validationErrors);

        return ResponseEntity.status(httpStatus).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableRequest(HttpMessageNotReadableException e, HttpServletRequest req){
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        String message = "Invalid request body. Please check the JSON format, transaction type, category, amount and date.";
        Map<String, String> validationErrors = new HashMap<>();

        return buildErrorResponse(message, httpStatus, req, validationErrors);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e
    ,HttpServletRequest req){

        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        Map<String, String> validationErrors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error ->
                validationErrors.putIfAbsent(error.getField(), error.getDefaultMessage())
        );
        String message = "Validation Failed";
        return buildErrorResponse(message, httpStatus, req, validationErrors);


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
