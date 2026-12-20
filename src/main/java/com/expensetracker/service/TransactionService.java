package com.expensetracker.service;

import com.expensetracker.enums.TransactionType;
import com.expensetracker.model.Transaction;
import com.expensetracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    TransactionService(TransactionRepository transactionRepository){
        this.transactionRepository = transactionRepository;
    }

    public Transaction addTransaction(Transaction transaction){
        if(transaction == null) return null;


        TransactionType type = transaction.getType();

        if(transaction.getId() != null){
            return null;
        }

        if(type == null || transaction.getDate() == null) return null;


        BigDecimal amount = transaction.getAmount();
        if(amount == null) return null;
        if(amount.compareTo(BigDecimal.ZERO) <= 0) return null;
        BigDecimal balance = getBalance();
        if(type == TransactionType.EXPENSE && balance.compareTo(amount) < 0) return null;

        return transactionRepository.save(transaction);

    }

    public Optional<Transaction> getTransactionById(Long id){
        return transactionRepository.findById(id);
    }

    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }

    public BigDecimal getTotalIncome(){
        BigDecimal totalIncome = BigDecimal.ZERO;

        List<Transaction> transactions = getAllTransactions();

        for (Transaction current : transactions) {
            if (current.getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(current.getAmount());
            }
        }

        return totalIncome;
    }

    public BigDecimal getTotalExpense(){
        BigDecimal totalExpense = BigDecimal.ZERO;

        List<Transaction>transactions = getAllTransactions();

        for(Transaction current: transactions){
            if(current.getType() == TransactionType.EXPENSE){
                totalExpense = totalExpense.add(current.getAmount());
            }
        }
        return totalExpense;
    }

    public BigDecimal getBalance(){
        BigDecimal totalIncome = getTotalIncome();
        BigDecimal totalExpense = getTotalExpense();

        return totalIncome.subtract(totalExpense);


    }

    public Transaction updateTransaction(Transaction transaction){
        if(transaction == null) return null;
        if(transaction.getId() == null) return null;
        Optional<Transaction> t = getTransactionById(transaction.getId());
        if(t.isEmpty()) return null;

        BigDecimal balance = getBalance();
        BigDecimal amount = transaction.getAmount();

        if(transaction.getType() == null || transaction.getDate() == null
                || transaction.getId() == null) return null;
        if(amount == null) return null;
        if(amount.compareTo(BigDecimal.ZERO) <= 0) return null;

        if(t.get().getType() == TransactionType.INCOME && transaction.getType() == TransactionType.INCOME){
            balance = balance.subtract(t.get().getAmount());
            balance = balance.add(transaction.getAmount());
        }

        if(t.get().getType() == TransactionType.INCOME && transaction.getType() == TransactionType.EXPENSE){

            balance = balance.subtract(t.get().getAmount());
            balance = balance.subtract(transaction.getAmount());
        }

        if(t.get().getType() == TransactionType.EXPENSE && transaction.getType() == TransactionType.INCOME){

            balance = balance.add(t.get().getAmount());
            balance = balance.add(transaction.getAmount());
        }

        if(t.get().getType() == TransactionType.EXPENSE && transaction.getType() == TransactionType.EXPENSE){

            balance = balance.add(t.get().getAmount());
            balance = balance.subtract(transaction.getAmount());
        }




        if(balance.compareTo(BigDecimal.ZERO) < 0) return null;




        return transactionRepository.update(transaction);
    }

    public boolean deleteTransaction(Long id){
        Optional<Transaction> t = getTransactionById(id);
        if(t.isEmpty()) return false;
        BigDecimal balance = getBalance();

        if(t.get().getType() == TransactionType.INCOME){
            BigDecimal newBal = balance.subtract(t.get().getAmount());
            if(newBal.compareTo(BigDecimal.ZERO) < 0) return false;
        }

        transactionRepository.deleteById(id);
        return true;
    }

    public List<Transaction> getTransactionsByType(TransactionType type){
        if(type == null) return null;

        List<Transaction> transactions = getAllTransactions();
        transactions.removeIf(transaction -> transaction.getType() != type);

        return transactions;
    }

    public List<Transaction> getTransactionsByDate(LocalDate date){
        if(date == null) return null;
        List<Transaction> transactions = getAllTransactions();
        transactions.removeIf(transaction -> !transaction.getDate().equals(date));

        return transactions;
    }

    public List<Transaction> getFilteredTransactionsByTypeAndDate(TransactionType type,
                                                                  LocalDate date){

        return transactionRepository.findAll().stream()
                .filter(tx -> type == null || tx.getType() == type)
                .filter(tx -> date == null || tx.getDate().equals(date)).toList();

    }
}
