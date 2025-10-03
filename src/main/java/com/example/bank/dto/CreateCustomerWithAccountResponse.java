package com.example.bank.dto;

public class CreateCustomerWithAccountResponse {
    private Long customerId;
    private AccountResponse initialAccount;

    public CreateCustomerWithAccountResponse() {}
    public CreateCustomerWithAccountResponse(Long customerId, AccountResponse initialAccount) {
        this.customerId = customerId;
        this.initialAccount = initialAccount;
    }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public AccountResponse getInitialAccount() { return initialAccount; }
    public void setInitialAccount(AccountResponse initialAccount) { this.initialAccount = initialAccount; }
}
