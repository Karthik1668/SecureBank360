package com.karthik.securebank360.dto;

import java.time.LocalDateTime;
import com.karthik.securebank360.entity.Transaction;

public class TransactionResponse {
    private Long id;
    private String type;
    private String status;
    private Double amount;
    private String fromAccountNumber;
    private String toAccountNumber;
    private String description;
    private LocalDateTime timestamp;

    public static TransactionResponse from(Transaction txn) {
        TransactionResponse res = new TransactionResponse();
        res.id = txn.getId();
        res.type = txn.getType().name();
        res.status = txn.getStatus().name();
        res.amount = txn.getAmount();
        // Deposits and loan payouts have no sender account, so guard against null
        res.fromAccountNumber = txn.getFromAccount() != null ? txn.getFromAccount().getAccountNumber() : null;
        res.toAccountNumber = txn.getToAccount() != null ? txn.getToAccount().getAccountNumber() : null;
        res.description = txn.getDescription();
        res.timestamp = txn.getTimestamp();
        return res;
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public Double getAmount() { return amount; }
    public String getFromAccountNumber() { return fromAccountNumber; }
    public String getToAccountNumber() { return toAccountNumber; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}