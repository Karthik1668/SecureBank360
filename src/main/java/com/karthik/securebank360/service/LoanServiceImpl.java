package com.karthik.securebank360.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Loan;
import com.karthik.securebank360.entity.LoanStatus;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.TransactionStatus;
import com.karthik.securebank360.entity.TransactionType;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.exception.ResourceNotFoundException;
import com.karthik.securebank360.repository.AccountRepository;
import com.karthik.securebank360.repository.LoanRepository;
import com.karthik.securebank360.repository.TransactionRepository;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    LoanServiceImpl(LoanRepository loanRepository,
                    AccountRepository accountRepository,
                    TransactionRepository transactionRepository) {
        this.loanRepository = loanRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Loan applyForLoan(User user, Double amount, String purpose) {
        if (amount == null || amount < 1.0) {
            throw new BadRequestException("Loan amount must be at least 1.00");
        }
        if (loanRepository.countByUserIdAndStatus(user.getId(), LoanStatus.PENDING) >= 3) {
            throw new BadRequestException("You can have at most 3 pending loans");
        }
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setAmount(amount);
        loan.setPurpose(purpose);
        loan.setStatus(LoanStatus.PENDING);
        return loanRepository.save(loan);
    }

    @Override
    @Transactional
    public Loan approveLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Only PENDING loans can be approved");
        }

        Account account = accountRepository.findByUserId(loan.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for loan applicant"));

        account.setBalance(account.getBalance() + loan.getAmount());
        accountRepository.save(account);

        Transaction payout = new Transaction();
        payout.setFromAccount(null); // Loan payouts have no sender account
        payout.setToAccount(account);
        payout.setAmount(loan.getAmount());
        payout.setType(TransactionType.DEPOSIT);
        payout.setStatus(TransactionStatus.SUCCESS);
        payout.setDescription("Loan disbursement");
        transactionRepository.save(payout);

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAt(LocalDateTime.now());
        return loanRepository.save(loan);
    }

    @Override
    public Loan rejectLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Only PENDING loans can be rejected");
        }

        loan.setStatus(LoanStatus.REJECTED);
        return loanRepository.save(loan);
    }

    @Override
    public List<Loan> getLoansByUser(User user) {
        return loanRepository.findByUserIdOrderByAppliedAtDesc(user.getId());
    }

    @Override
    public List<Loan> getPendingLoans() {
        return loanRepository.findByStatus(LoanStatus.PENDING);
    }
}