package com.example.bank.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bank.dto.DepositRequest;
import com.example.bank.dto.TransactionResponse;
import com.example.bank.dto.TransferRequest;
import com.example.bank.dto.WithdrawRequest;
import com.example.bank.entity.Account;
import com.example.bank.entity.Transaction;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private void saveTransaction(Account account, String type, double amount, String desc) {
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setDescription(desc);
        transactionRepository.save(transaction);
    }

    public String deposit(DepositRequest request) {
        if (request.getAmount() <= 0) {
            return "Amount must be positive";
        }
        return accountRepository.findById(request.getAccountId())
                .map(a -> {
                    a.setBalance(a.getBalance() + request.getAmount());
                    accountRepository.save(a);
                    saveTransaction(a, "DEPOSIT", request.getAmount(), "Deposited amount");
                    return "Deposit successful";
                })
                .orElse("Account not found");
    }

    public String withdraw(WithdrawRequest request) {
        if (request.getAmount() <= 0) {
            return "Amount must be positive";
        }
        return accountRepository.findById(request.getAccountId())
                .map(a -> {
                    if (a.getBalance() >= request.getAmount()) {
                        a.setBalance(a.getBalance() - request.getAmount());
                        accountRepository.save(a);
                        saveTransaction(a, "WITHDRAW", request.getAmount(), "Withdrawn amount");
                        return "Withdrawal successful";
                    } else {
                        return "Insufficient balance";
                    }
                })
                .orElse("Account not found");
    }

    public String transfer(TransferRequest request) {
        if (request.getAmount() <= 0) {
            return "Amount must be positive";
        }
        if (request.getFromAccountId().equals(request.getToAccountId())) {
            return "Source and destination accounts must differ";
        }
        Account from = accountRepository.findById(request.getFromAccountId()).orElse(null);
        Account to = accountRepository.findById(request.getToAccountId()).orElse(null);

        if (from == null || to == null) {
            return "One or both accounts not found";
        }
        if (from.getBalance() < request.getAmount()) {
            return "Insufficient balance in source account";
        }

        from.setBalance(from.getBalance() - request.getAmount());
        to.setBalance(to.getBalance() + request.getAmount());
        accountRepository.save(from);
        accountRepository.save(to);

        saveTransaction(from, "TRANSFER", request.getAmount(), "Transferred to account " + to.getAccountId());
        saveTransaction(to, "TRANSFER", request.getAmount(), "Received from account " + from.getAccountId());

        return "Transfer successful";
    }

    public List<TransactionResponse> getHistory(Long accountId) {
        return accountRepository.findById(accountId)
                .map(a -> transactionRepository.findByAccount(a).stream()
                        .map(t -> {
                            TransactionResponse response = new TransactionResponse();
                            response.setTransactionId(t.getTransactionId());
                            response.setAccountId(t.getAccount().getAccountId());
                            response.setType(t.getType());
                            response.setAmount(t.getAmount());
                            response.setTransactionDate(t.getTransactionDate());
                            response.setDescription(t.getDescription());
                            return response;
                        })
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }
}
