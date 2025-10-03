package com.example.bank.service;

import java.util.List;

import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.CustomerResponse;
import com.example.bank.dto.UpdateCustomerRequest;

public interface AdminService {
    List<CustomerResponse> getAllCustomers();
    String updateCustomer(Long customerId, UpdateCustomerRequest request);
    String createAccountForCustomer(CreateAccountRequest request);
    String deleteCustomer(Long customerId);
}
