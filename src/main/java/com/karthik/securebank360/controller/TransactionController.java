package com.karthik.securebank360.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Role;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.service.AccountService;
import com.karthik.securebank360.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;

    TransactionController(TransactionService transactionService, AccountService accountService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@RequestParam String fromAccountNumber,
                                                @RequestParam String toAccountNumber,
                                                @RequestParam Double amount,
                                                @RequestParam(required = false) String description,
                                                @AuthenticationPrincipal User currentUser) {

        Account fromAccount = accountService.getAccountByAccountNumber(fromAccountNumber);
        if (!fromAccount.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only transfer from your own account");
        }
        return ResponseEntity.ok(
                transactionService.transferFunds(fromAccountNumber, toAccountNumber, amount, description));
    }

    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<List<Transaction>> getStatement(@PathVariable String accountNumber,
                                                          @AuthenticationPrincipal User currentUser) {

        Account account = accountService.getAccountByAccountNumber(accountNumber);
        boolean isOwner = account.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own statement");
        }
        return ResponseEntity.ok(transactionService.getRecentTransactions(accountNumber));
    }
}