package com.karthik.securebank360.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.karthik.securebank360.dto.AccountResponse;
import com.karthik.securebank360.dto.ChangePasswordRequest;
import com.karthik.securebank360.dto.SetUpiPinRequest;
import com.karthik.securebank360.dto.VerifyPinRequest;
import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Role;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.service.AccountService;
import com.karthik.securebank360.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    AccountController(AccountService accountService,
                      UserService userService,
                      PasswordEncoder passwordEncoder) {
        this.accountService = accountService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public ResponseEntity<AccountResponse> getMyAccount(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(AccountResponse.from(accountService.getAccountByUser(currentUser)));
    }

    @PostMapping("/balance")
    public ResponseEntity<?> checkBalance(@Valid @RequestBody VerifyPinRequest request,
                                          @AuthenticationPrincipal User currentUser) {
        if (currentUser.getUpiPin() == null) {
            throw new BadRequestException("Please set your 6-digit UPI PIN first in Profile & Security");
        }
        if (!passwordEncoder.matches(request.getUpiPin(), currentUser.getUpiPin())) {
            throw new BadRequestException("Incorrect UPI PIN");
        }
        Account account = accountService.getAccountByUser(currentUser);
        return ResponseEntity.ok(Map.of(
                "accountNumber", account.getAccountNumber(),
                "accountType", account.getAccountType().name(),
                "upiId", account.getUpiId(),
                "balance", account.getBalance()));
    }

    @PutMapping("/upi-pin")
    public ResponseEntity<AccountResponse> setUpiPin(@Valid @RequestBody SetUpiPinRequest request,
                                                     @AuthenticationPrincipal User currentUser) {
        userService.setUpiPin(currentUser, request.getPassword(), request.getPin());
        return ResponseEntity.ok(AccountResponse.from(accountService.getAccountByUser(currentUser)));
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                            @AuthenticationPrincipal User currentUser) {
        userService.changePassword(currentUser, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber,
                                                      @AuthenticationPrincipal User currentUser) {
        Account account = accountService.getAccountByAccountNumber(accountNumber);
        boolean isOwner = account.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own account");
        }
        return ResponseEntity.ok(AccountResponse.from(account));
    }
}