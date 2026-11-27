package com.karthik.securebank360.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.karthik.securebank360.entity.Account;
import com.karthik.securebank360.entity.Loan;
import com.karthik.securebank360.entity.LoanStatus;
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.repository.AccountRepository;
import com.karthik.securebank360.repository.LoanRepository;
import com.karthik.securebank360.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private User user;
    private Account account;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFullName("Karthik");
        user.setEmail("karthik@test.com");

        account = new Account();
        account.setId(10L);
        account.setUser(user);
        account.setAccountNumber("1111111111");
        account.setBalance(5000.0);
    }

    @Test
    void applyForLoan_underLimit_savesPendingLoan() {
        when(loanRepository.countByUserIdAndStatus(1L, LoanStatus.PENDING)).thenReturn(2L);
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan loan = loanService.applyForLoan(user, 25000.0, "Education");

        assertEquals(LoanStatus.PENDING, loan.getStatus());
        assertEquals(25000.0, loan.getAmount());
    }

    @Test
    void applyForLoan_atThreePendingLimit_throwsBadRequest() {
        when(loanRepository.countByUserIdAndStatus(1L, LoanStatus.PENDING)).thenReturn(3L);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                loanService.applyForLoan(user, 10000.0, "Fourth loan"));

        assertEquals("You can have at most 3 pending loans", ex.getMessage());
        verify(loanRepository, never()).save(any());
    }

    @Test
    void approveLoan_pendingLoan_creditsBalanceAndLogsDisbursement() {
        Loan loan = new Loan();
        loan.setId(7L);
        loan.setUser(user);
        loan.setAmount(20000.0);
        loan.setStatus(LoanStatus.PENDING);

        when(loanRepository.findById(7L)).thenReturn(Optional.of(loan));
        when(accountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan approved = loanService.approveLoan(7L);

        assertEquals(LoanStatus.APPROVED, approved.getStatus());
        assertNotNull(approved.getApprovedAt());
        assertEquals(25000.0, account.getBalance());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void approveLoan_alreadyApproved_throwsBadRequest() {
        Loan loan = new Loan();
        loan.setId(7L);
        loan.setStatus(LoanStatus.APPROVED);

        when(loanRepository.findById(7L)).thenReturn(Optional.of(loan));

        assertThrows(BadRequestException.class, () -> loanService.approveLoan(7L));
        verify(accountRepository, never()).save(any());
    }
}