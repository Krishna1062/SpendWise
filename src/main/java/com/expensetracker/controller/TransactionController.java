package com.expensetracker.controller;

import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.enums.TransactionType;
import com.expensetracker.exception.InvalidTransactionException;
import com.expensetracker.mapper.TransactionMapper;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionMapper transactionMapper;
    private final TransactionService transactionService;
    TransactionController(TransactionService transactionService, TransactionMapper transactionMapper){
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody TransactionRequest request){
        Transaction t = transactionService.addTransaction(transactionMapper.toModel(request));
        TransactionResponse response = transactionMapper.toResponse(t);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable Long id){

        Transaction transaction = transactionService.getTransactionById(id);

        return transactionMapper.toResponse(transaction);

    }

    @PutMapping("/{id}")
    public TransactionResponse updateById(@PathVariable Long id, @Valid @RequestBody TransactionRequest request){
        Transaction transaction = transactionMapper.toModel(request);
        transaction.setId(id);
        Transaction t = transactionService.updateTransaction(transaction);
        return transactionMapper.toResponse(t);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id){
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/income")
    public BigDecimal getIncome(){
        return transactionService.getTotalIncome();
    }

    @GetMapping("/expense")
    public BigDecimal getExpense(){
        return transactionService.getTotalExpense();
    }

    @GetMapping("/balance")
    public BigDecimal getBalance(){
        return transactionService.getBalance();
    }

    @GetMapping()
    public List<TransactionResponse> getAll  (@RequestParam(required = false) TransactionType type,
                                       @RequestParam(required = false)
                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                       LocalDate date){

        List<Transaction> allTransactions = transactionService.getFilteredTransactionsByTypeAndDate(type, date);
        return transactionMapper.toResponseList(allTransactions);
    }


}
