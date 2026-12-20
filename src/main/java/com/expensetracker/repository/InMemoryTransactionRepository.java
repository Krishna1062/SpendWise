package com.expensetracker.repository;

import com.expensetracker.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTransactionRepository implements TransactionRepository{
    private final AtomicLong cnt = new AtomicLong(0);


    private final LinkedHashMap<Long, Transaction> transactions = new LinkedHashMap<>();

    @Override
    public Transaction save(Transaction transaction) {

        if(transaction.getId() == null){
            Long id = cnt.incrementAndGet();
            transaction.setId(id);
            transactions.put(id, transaction);

        }
        else{
            return update(transaction);
        }
        return transaction;
    }

    @Override
    public List<Transaction> findAll(){

//        transactions.forEach((key, value)->{
//            listOfTransactions.add(value);
//        });

        return new ArrayList<>(transactions.values());
    }

    @Override
    public Optional<Transaction> findById(Long id){
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public boolean existsById(Long id){

        return transactions.containsKey(id);

    }

    @Override
    public void deleteById(Long id) {
        transactions.remove(id);
    }

    @Override
    public Transaction update(Transaction transaction) {
        Transaction t = transactions.replace(transaction.getId(), transaction);
        if(t == null) return null;
        return transaction;
    }
}
