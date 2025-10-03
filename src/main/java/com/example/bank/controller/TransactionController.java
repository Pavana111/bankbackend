package com.example.bank.controller;



import com.example.bank.dto.*;
import com.example.bank.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // Deposit
    @PostMapping("/deposit")
    public String deposit(@RequestBody DepositRequest request) {
        return transactionService.deposit(request);
    }

    // Withdraw
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody WithdrawRequest request) {
        return transactionService.withdraw(request);
    }

    // Transfer money
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferRequest request) {
        return transactionService.transfer(request);
    }

    // Transaction history
    @GetMapping("/{accountId}/history")
    public List<TransactionResponse> getHistory(@PathVariable Long accountId) {
        return transactionService.getHistory(accountId);
    }
}
