package com.expensetracker.repository;

import com.expensetracker.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    List<Transaction> findAll();

    Optional<Transaction> findById(Long id);

    boolean existsById(Long id);

    void deleteById(Long id);

    Transaction update(Transaction transaction);


}
