package com.karthik.securebank360.dto;

import java.time.LocalDateTime;
import com.karthik.securebank360.entity.Account;

public class AccountResponse {
    private Long id;
    private String accountNumber;
    private String accountType;
    private Double balance;
    private String upiId;
    private String ownerName;
    private boolean upiPinSet;
    private LocalDateTime createdAt;

    public static AccountResponse from(Account account) {
        AccountResponse res = new AccountResponse();
        res.id = account.getId();
        res.accountNumber = account.getAccountNumber();
        res.accountType = account.getAccountType().name();
        res.balance = account.getBalance();
        res.upiId = account.getUpiId();
        res.ownerName = account.getUser().getFullName();
        res.upiPinSet = account.getUser().getUpiPin() != null;
        res.createdAt = account.getCreatedAt();
        return res;
    }

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getAccountType() { return accountType; }
    public Double getBalance() { return balance; }
    public String getUpiId() { return upiId; }
    public String getOwnerName() { return ownerName; }
    public boolean isUpiPinSet() { return upiPinSet; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}