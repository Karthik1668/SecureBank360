package com.karthik.securebank360.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.karthik.securebank360.dto.TransactionResponse;
import com.karthik.securebank360.dto.TransferRequest;
import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Role;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.service.AccountService;
import com.karthik.securebank360.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    TransactionController(TransactionService transactionService,
                          AccountService accountService,
                          PasswordEncoder passwordEncoder) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                        @AuthenticationPrincipal User currentUser) {
        Account fromAccount = accountService.getAccountByAccountNumber(request.getFromAccountNumber());
        if (!fromAccount.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only transfer from your own account");
        }
        if (currentUser.getUpiPin() == null) {
            throw new BadRequestException("Please set your 6-digit UPI PIN before transferring");
        }
        if (!passwordEncoder.matches(request.getUpiPin(), currentUser.getUpiPin())) {
            throw new BadRequestException("Incorrect UPI PIN");
        }

        Transaction txn = transactionService.transferFunds(
                request.getFromAccountNumber(),
                request.getToAccountNumber(),
                request.getAmount().doubleValue(),
                request.getDescription());
        return ResponseEntity.ok(TransactionResponse.from(txn));
    }

    @GetMapping("/statement/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getStatement(@PathVariable String accountNumber,
                                                                  @AuthenticationPrincipal User currentUser) {
        Account account = accountService.getAccountByAccountNumber(accountNumber);
        boolean isOwner = account.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own statement");
        }
        List<TransactionResponse> list = transactionService.getRecentTransactions(accountNumber).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }
}