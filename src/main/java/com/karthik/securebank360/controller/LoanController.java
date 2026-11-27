package com.karthik.securebank360.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.karthik.securebank360.dto.LoanRequest;
import com.karthik.securebank360.dto.LoanResponse;
import com.karthik.securebank360.entity.Loan;
import com.karthik.securebank360.entity.Role;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.service.LoanService;
import com.karthik.securebank360.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final UserService userService;

    LoanController(LoanService loanService, UserService userService) {
        this.loanService = loanService;
        this.userService = userService;
    }

    @PostMapping("/apply")
    public ResponseEntity<LoanResponse> applyForLoan(@Valid @RequestBody LoanRequest request,
                                                     @AuthenticationPrincipal User currentUser) {
        Loan loan = loanService.applyForLoan(currentUser, request.getAmount().doubleValue(), request.getPurpose());
        return ResponseEntity.ok(LoanResponse.from(loan));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LoanResponse>> getPendingLoans() {
        List<LoanResponse> list = loanService.getPendingLoans().stream()
                .map(LoanResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/approve/{loanId}")
    public ResponseEntity<LoanResponse> approveLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(LoanResponse.from(loanService.approveLoan(loanId)));
    }

    @PutMapping("/reject/{loanId}")
    public ResponseEntity<LoanResponse> rejectLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(LoanResponse.from(loanService.rejectLoan(loanId)));
    }

    @GetMapping("/loansByUser")
    public ResponseEntity<List<LoanResponse>> getLoanByUser(@RequestParam(required = false) String email,
                                                            @AuthenticationPrincipal User currentUser) {
        User target = currentUser;
        if (email != null && !email.equalsIgnoreCase(currentUser.getEmail())) {
            if (currentUser.getRole() != Role.ADMIN) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own loans");
            }
            target = userService.findByEmail(email);
        }
        List<LoanResponse> list = loanService.getLoansByUser(target).stream()
                .map(LoanResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }
}