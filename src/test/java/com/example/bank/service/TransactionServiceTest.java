package com.example.bank.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.bank.dto.DepositRequest;
import com.example.bank.dto.TransferRequest;
import com.example.bank.dto.WithdrawRequest;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountType;
import com.example.bank.entity.Customer;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @InjectMocks TransactionService transactionService;

    private Account source;
    private Account target;

    @BeforeEach
    void init(){
        Customer c = new Customer();
        c.setId(1L);
        source = new Account();
        source.setAccountId(10L);
        source.setAccountType(AccountType.SAVINGS);
        source.setBalance(500.0);
        source.setCustomer(c);
        target = new Account();
        target.setAccountId(11L);
        target.setAccountType(AccountType.CURRENT);
        target.setBalance(200.0);
        target.setCustomer(c);
    }

    @Test
    void deposit_success(){
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv->inv.getArgument(0));
        DepositRequest req = new DepositRequest();
        req.setAccountId(10L);
        req.setAmount(100.0);
        String msg = transactionService.deposit(req);
        assertEquals("Deposit successful", msg);
        assertEquals(600.0, source.getBalance(), 0.001);
    }

    @Test
    void deposit_negative(){
        DepositRequest req = new DepositRequest();
        req.setAccountId(10L);
        req.setAmount(-5.0);
        assertEquals("Amount must be positive", transactionService.deposit(req));
    }

    @Test
    void deposit_accountNotFound(){
        when(accountRepository.findById(10L)).thenReturn(Optional.empty());
        DepositRequest req = new DepositRequest();
        req.setAccountId(10L); req.setAmount(50);
        assertEquals("Account not found", transactionService.deposit(req));
    }

    @Test
    void withdraw_success(){
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv->inv.getArgument(0));
        WithdrawRequest req = new WithdrawRequest();
        req.setAccountId(10L);
        req.setAmount(100.0);
        String msg = transactionService.withdraw(req);
        assertEquals("Withdrawal successful", msg);
        assertEquals(400.0, source.getBalance(), 0.001);
    }

    @Test
    void withdraw_insufficient(){
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        WithdrawRequest req = new WithdrawRequest();
        req.setAccountId(10L);
        req.setAmount(1000.0);
        assertEquals("Insufficient balance", transactionService.withdraw(req));
    }

    @Test
    void withdraw_accountNotFound(){
        when(accountRepository.findById(10L)).thenReturn(Optional.empty());
        WithdrawRequest req = new WithdrawRequest();
        req.setAccountId(10L); req.setAmount(10);
        assertEquals("Account not found", transactionService.withdraw(req));
    }

    @Test
    void transfer_success(){
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(11L)).thenReturn(Optional.of(target));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv->inv.getArgument(0));
        TransferRequest req = new TransferRequest();
        req.setFromAccountId(10L);
        req.setToAccountId(11L);
        req.setAmount(150.0);
        String msg = transactionService.transfer(req);
        assertEquals("Transfer successful", msg);
        assertEquals(350.0, source.getBalance(), 0.001);
        assertEquals(350.0, target.getBalance(), 0.001);
    }

    @Test
    void transfer_sameAccount(){
        TransferRequest req = new TransferRequest();
        req.setFromAccountId(10L);
        req.setToAccountId(10L);
        req.setAmount(50.0);
        assertEquals("Source and destination accounts must differ", transactionService.transfer(req));
    }

    @Test
    void transfer_insufficientBalance(){
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(11L)).thenReturn(Optional.of(target));
        TransferRequest req = new TransferRequest();
        req.setFromAccountId(10L); req.setToAccountId(11L); req.setAmount(10_000);
        assertEquals("Insufficient balance in source account", transactionService.transfer(req));
    }

    @Test
    void transfer_accountsNotFound(){
        when(accountRepository.findById(10L)).thenReturn(Optional.empty());
        TransferRequest req = new TransferRequest();
        req.setFromAccountId(10L); req.setToAccountId(11L); req.setAmount(10);
        assertEquals("One or both accounts not found", transactionService.transfer(req));
    }
}
