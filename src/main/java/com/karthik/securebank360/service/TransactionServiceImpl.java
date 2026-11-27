package com.karthik.securebank360.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.TransactionStatus;
import com.karthik.securebank360.entity.TransactionType;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.exception.ResourceNotFoundException;
import com.karthik.securebank360.repository.AccountRepository;
import com.karthik.securebank360.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionLogService transactionLogService;

    TransactionServiceImpl(AccountRepository accountRepository,
                           TransactionRepository transactionRepository,
                           TransactionLogService transactionLogService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionLogService = transactionLogService;
    }

    @Override
    @Transactional
    public Transaction transferFunds(String fromAccountNumber, String toAccountOrUpi, Double amount, String description) {
        if (amount == null || amount <= 0) {
            throw new BadRequestException("Transfer amount must be greater than zero");
        }

        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found: " + fromAccountNumber));

        String target = toAccountOrUpi.trim();
        Account toAccount = target.contains("@")
                ? accountRepository.findByUpiId(target.toLowerCase())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination UPI ID not found: " + target))
                : accountRepository.findByAccountNumber(target)
                        .orElseThrow(() -> new ResourceNotFoundException("Destination account not found: " + target));

        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }

        if (fromAccount.getBalance() < amount) {
            transactionLogService.logFailedTransaction(fromAccount, toAccount, amount, "Failed: Insufficient balance");
            throw new BadRequestException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction txn = new Transaction();
        txn.setAmount(amount);
        txn.setFromAccount(fromAccount);
        txn.setToAccount(toAccount);
        txn.setDescription(description);
        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setType(TransactionType.TRANSFER);
        return transactionRepository.save(txn);
    }

    @Override
    @Transactional
    public Transaction depositFunds(String accountNumber, Double amount, String description) {
        if (amount == null || amount <= 0) {
            throw new BadRequestException("Deposit amount must be greater than zero");
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        Transaction txn = new Transaction();
        txn.setAmount(amount);
        txn.setFromAccount(null); // Deposits have no sender account
        txn.setToAccount(account);
        txn.setDescription((description != null && !description.isBlank()) ? description : "Admin deposit");
        txn.setStatus(TransactionStatus.SUCCESS);
        txn.setType(TransactionType.DEPOSIT);
        return transactionRepository.save(txn);
    }

    @Override
    public List<Transaction> getRecentTransactions(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        return transactionRepository.findTop10ByFromAccountOrToAccountOrderByTimestampDesc(account, account);
    }
}