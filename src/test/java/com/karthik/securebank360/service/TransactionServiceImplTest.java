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
import com.karthik.securebank360.entity.Transaction;
import com.karthik.securebank360.entity.TransactionStatus;
import com.karthik.securebank360.entity.TransactionType;
import com.karthik.securebank360.exception.BadRequestException;
import com.karthik.securebank360.repository.AccountRepository;
import com.karthik.securebank360.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionLogService transactionLogService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Account sender;
    private Account receiver;

    @BeforeEach
    void setUp() {
        sender = new Account();
        sender.setId(1L);
        sender.setAccountNumber("1111111111");
        sender.setUpiId("sender1@securebank360");
        sender.setBalance(10000.0);

        receiver = new Account();
        receiver.setId(2L);
        receiver.setAccountNumber("2222222222");
        receiver.setUpiId("receiver2@securebank360");
        receiver.setBalance(2000.0);
    }

    @Test
    void transferFunds_success_updatesBothBalancesAndSavesTransaction() {
        when(accountRepository.findByAccountNumber("1111111111")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumber("2222222222")).thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.transferFunds("1111111111", "2222222222", 2500.0, "Rent");

        assertEquals(7500.0, sender.getBalance());
        assertEquals(4500.0, receiver.getBalance());
        assertEquals(TransactionStatus.SUCCESS, result.getStatus());
        assertEquals(TransactionType.TRANSFER, result.getType());
        verify(accountRepository, times(2)).save(any(Account.class));
    }

    @Test
    void transferFunds_byUpiId_resolvesReceiverByUpi() {
        when(accountRepository.findByAccountNumber("1111111111")).thenReturn(Optional.of(sender));
        when(accountRepository.findByUpiId("receiver2@securebank360")).thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.transferFunds("1111111111", "receiver2@securebank360", 500.0, "UPI pay");

        assertEquals(9500.0, sender.getBalance());
        assertEquals(2500.0, receiver.getBalance());
        assertEquals(TransactionStatus.SUCCESS, result.getStatus());
    }

    @Test
    void transferFunds_insufficientBalance_logsFailedTransactionAndThrows() {
        when(accountRepository.findByAccountNumber("1111111111")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumber("2222222222")).thenReturn(Optional.of(receiver));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                transactionService.transferFunds("1111111111", "2222222222", 50000.0, "Too high"));

        assertEquals("Insufficient balance", ex.getMessage());
        assertEquals(10000.0, sender.getBalance()); // unchanged
        verify(transactionLogService).logFailedTransaction(eq(sender), eq(receiver), eq(50000.0), anyString());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transferFunds_sameAccount_throwsBadRequest() {
        when(accountRepository.findByAccountNumber("1111111111")).thenReturn(Optional.of(sender));

        assertThrows(BadRequestException.class, () ->
                transactionService.transferFunds("1111111111", "1111111111", 100.0, "Self"));
    }

    @Test
    void depositFunds_creditsAccountAndLogsDepositWithNullSender() {
        when(accountRepository.findByAccountNumber("1111111111")).thenReturn(Optional.of(sender));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction txn = transactionService.depositFunds("1111111111", 5000.0, "Cash deposit");

        assertEquals(15000.0, sender.getBalance());
        assertNull(txn.getFromAccount());
        assertEquals(TransactionType.DEPOSIT, txn.getType());
        assertEquals(TransactionStatus.SUCCESS, txn.getStatus());
    }
}