package com.expensetracker.mapper;

import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.exception.InvalidTransactionException;
import com.expensetracker.exception.TransactionNotFoundException;
import com.expensetracker.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TransactionMapper {
    public Transaction toModel(TransactionRequest request){
        if(request == null) return null;

        return new Transaction(request.amount, request.description, request.date, request.type, request.category);

    }

    public TransactionResponse toResponse(Transaction transaction){
        if(transaction == null) return null;

        return new TransactionResponse(transaction.getId(), transaction.getAmount(), transaction.getType(), transaction.getCategory(), transaction.getDescription(), transaction.getDate(), transaction.getCreatedAt());
    }

    public List<TransactionResponse> toResponseList(List<Transaction> allTransactions){
        List<TransactionResponse> allTransactionsResponse = new ArrayList<>();

        for(Transaction it: allTransactions){
            allTransactionsResponse.add(toResponse(it));
        }

        return allTransactionsResponse;
    }
}
