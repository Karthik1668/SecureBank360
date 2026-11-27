package com.karthik.securebank360.service;

import java.util.List;
import com.karthik.securebank360.entity.Transaction;

public interface TransactionService {
    Transaction transferFunds(String fromAccountNumber, String toAccountNumber, Double amount, String description);
    Transaction depositFunds(String accountNumber, Double amount, String description);
    List<Transaction> getRecentTransactions(String accountNumber);
}