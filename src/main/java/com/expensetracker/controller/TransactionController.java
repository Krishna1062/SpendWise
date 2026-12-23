package com.expensetracker.controller;

import com.expensetracker.enums.TransactionType;
import com.expensetracker.exception.InvalidTransactionException;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.TransactionService;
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

    private final TransactionService transactionService;
    TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody Transaction transaction){
        Transaction t = transactionService.addTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(t);
    }

    @GetMapping("/{id}")
    public Transaction getById(@PathVariable Long id){

        return transactionService.getTransactionById(id);

    }

    @PutMapping("/{id}")
    public Transaction updateById(@PathVariable Long id, @RequestBody Transaction transaction){

        if(transaction.getId() == null) transaction.setId(id);
        if(transaction.getId().equals(id)){
            Transaction t = transactionService.updateTransaction(transaction);
            return t;
        }
        throw new InvalidTransactionException("Id does not match");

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
    public List<Transaction> getAll  (@RequestParam(required = false) TransactionType type,
                                       @RequestParam(required = false)
                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                       LocalDate date){

        return transactionService.getFilteredTransactionsByTypeAndDate(type, date);
    }


}
