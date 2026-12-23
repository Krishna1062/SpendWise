package com.expensetracker.service;

import com.expensetracker.enums.TransactionType;
import com.expensetracker.exception.InsufficientBalanceException;
import com.expensetracker.exception.InvalidTransactionException;
import com.expensetracker.exception.TransactionNotFoundException;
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

    private void validateTransaction(Transaction transaction){
        if(transaction == null) throw new InvalidTransactionException("Transaction is empty");
        if(transaction.getType() == null) throw new InvalidTransactionException("Transaction type cannot be null");
        if(transaction.getDate() == null) throw new InvalidTransactionException("Transaction date cannot be null");
        if(transaction.getAmount() == null) throw new InvalidTransactionException("Transaction amount cannot be null");
        if(transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) throw new InvalidTransactionException("Transaction amount should be greater than 0");
    }

    public Transaction addTransaction(Transaction transaction){
        validateTransaction(transaction);
        TransactionType type = transaction.getType();

        if(transaction.getId() != null){
            throw new InvalidTransactionException("Transaction id will be generated automatically do not provide it");
        }


        BigDecimal amount = transaction.getAmount();
        BigDecimal balance = getBalance();
        if(type == TransactionType.EXPENSE && balance.compareTo(amount) < 0) throw new InsufficientBalanceException("Insufficient balance. Available balance is ₹ "+ balance +" and the requested expense is ₹ " + amount);

        return transactionRepository.save(transaction);

    }

    public Transaction getTransactionById(Long id){
        Optional<Transaction> transaction = transactionRepository.findById(id);
        if(transaction.isEmpty()) throw new TransactionNotFoundException(id);
        return transaction.get();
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
        validateTransaction(transaction);
        if(transaction.getId() == null) throw new InvalidTransactionException("Transaction id is not provided");
        Transaction existingTransaction = getTransactionById(transaction.getId());

        BigDecimal balance = getBalance();
        BigDecimal amount = transaction.getAmount();



        if(existingTransaction.getType() == TransactionType.INCOME &&
                transaction.getType() == TransactionType.INCOME){
            balance = balance.subtract(existingTransaction.getAmount());
            balance = balance.add(transaction.getAmount());
        }

        if(existingTransaction.getType() == TransactionType.INCOME &&
                transaction.getType() == TransactionType.EXPENSE){

            balance = balance.subtract(existingTransaction.getAmount());
            balance = balance.subtract(transaction.getAmount());
        }

        if(existingTransaction.getType() == TransactionType.EXPENSE
                && transaction.getType() == TransactionType.INCOME){

            balance = balance.add(existingTransaction.getAmount());
            balance = balance.add(transaction.getAmount());
        }

        if(existingTransaction.getType() == TransactionType.EXPENSE &&
                transaction.getType() == TransactionType.EXPENSE){

            balance = balance.add(existingTransaction.getAmount());
            balance = balance.subtract(transaction.getAmount());
        }




        if(balance.compareTo(BigDecimal.ZERO) < 0) throw new InsufficientBalanceException("Updating this transaction would result in a negative balance of ₹ " +balance);




        return transactionRepository.update(transaction);
    }

    public void deleteTransaction(Long id){
        Transaction transaction = getTransactionById(id);
        BigDecimal balance = getBalance();

        if(transaction.getType() == TransactionType.INCOME){
            BigDecimal newBal = balance.subtract(transaction.getAmount());
            if(newBal.compareTo(BigDecimal.ZERO) < 0) throw new InsufficientBalanceException("Deleting this income will make current balance negative");
        }

        transactionRepository.deleteById(id);
    }

    public List<Transaction> getTransactionsByType(TransactionType type){
        if(type == null) throw new InvalidTransactionException("Transaction type is not specified");

        List<Transaction> transactions = getAllTransactions();
        transactions.removeIf(transaction -> transaction.getType() != type);

        return transactions;
    }

    public List<Transaction> getTransactionsByDate(LocalDate date){
        if(date == null) throw new InvalidTransactionException("Transaction date is not specified");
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
