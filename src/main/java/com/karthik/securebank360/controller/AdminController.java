package com.karthik.securebank360.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.karthik.securebank360.dto.DepositRequest;
import com.karthik.securebank360.dto.TransactionResponse;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final TransactionService transactionService;

    AdminController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    public ResponseEntity<TransactionResponse> deposit(@PathVariable String accountNumber,
                                                       @Valid @RequestBody DepositRequest request) {
        Transaction txn = transactionService.depositFunds(
                accountNumber,
                request.getAmount().doubleValue(),
                request.getDescription());
        return ResponseEntity.ok(TransactionResponse.from(txn));
    }
}