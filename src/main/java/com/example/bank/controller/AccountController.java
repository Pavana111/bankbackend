package com.example.bank.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bank.dto.AccountDTO;
import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // Create account for customer (initialize balance = 0) - delegate to service
    @PostMapping("/create")
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        AccountResponse response = accountService.createAccountReturn(request);
        return response==null ? ResponseEntity.badRequest().build() : ResponseEntity.ok(response);
    }

    // Get account details
    @GetMapping("/{accountId}")
    public AccountResponse getAccount(@PathVariable Long accountId) {
        return accountService.getAccount(accountId);
    }

    // New: lookup by external 6-digit account number
    @GetMapping("/by-number/{accountNumber}")
    public ResponseEntity<AccountResponse> getByAccountNumber(@PathVariable String accountNumber){
        AccountResponse resp = accountService.getByAccountNumber(accountNumber);
        return resp==null ? ResponseEntity.notFound().build() : ResponseEntity.ok(resp);
    }

    // Calculate interest
    @GetMapping("/{accountId}/interest")
    public double calculateInterest(@PathVariable Long accountId) {
        return accountService.calculateInterest(accountId);
    }

    // Get accounts for a customer
    @GetMapping("/customer/{customerId}")
    public List<AccountResponse> getAccountsForCustomer(@PathVariable Long customerId){
        return accountService.getAccountsForCustomer(customerId);
    }

    // Update per-account editable fields (email, phone, address)
    @PutMapping("/{accountId}/snapshot")
    public ResponseEntity<AccountResponse> updateAccountSnapshot(@PathVariable Long accountId, @RequestBody AccountDTO update){
        AccountResponse resp = accountService.updateAccountSnapshot(accountId, update);
        return resp==null ? ResponseEntity.notFound().build() : ResponseEntity.ok(resp);
    }

    // Get all accounts (minimal fields)
    @GetMapping("/all")
    public List<AccountResponse> getAllAccounts(){
        return accountService.getAllMinimal();
    }
}
