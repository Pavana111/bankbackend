package com.example.bank.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.bank.dto.AccountDTO;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.CustomerDTO;
import com.example.bank.dto.CustomerResponse;
import com.example.bank.dto.UpdateCustomerRequest;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountType;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    // Conversion method to return CustomerResponse list
    @Override
    public List<CustomerResponse> getAllCustomers() {
        return getAllCustomersAsDTO().stream()
                .map(dto -> {
                    CustomerResponse response = new CustomerResponse();
                    response.setId(dto.getId());
                    response.setName(dto.getName());
                    response.setEmail(dto.getEmail());
                    response.setPhone(dto.getPhone());
                    response.setAge(dto.getAge());
                    return response;
                })
                .collect(Collectors.toList());
    }

    // Rename existing method to avoid conflict
    public List<CustomerDTO> getAllCustomersAsDTO() {
        return customerRepository.findAll().stream()
                .map(c -> {
                    CustomerDTO dto = new CustomerDTO();
                    dto.setId(c.getId());
                    dto.setName(c.getName());
                    dto.setEmail(c.getEmail());
                    dto.setPhone(c.getPhone());
                    dto.setAge(c.getAge());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public String updateCustomer(Long customerId, CustomerDTO customerDTO) {
        return customerRepository.findById(customerId)
                .map(c -> {
                    c.setName(customerDTO.getName());
                    c.setPhone(customerDTO.getPhone());
                    c.setAge(customerDTO.getAge());
                    customerRepository.save(c);
                    return "Customer updated successfully";
                })
                .orElse("Customer not found");
    }

    // Conversion method for updateCustomer with UpdateCustomerRequest
    @Override
    public String updateCustomer(Long customerId, UpdateCustomerRequest request) {
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setName(request.getName());
        customerDTO.setPhone(request.getPhone());
        customerDTO.setAge(request.getAge());
        return updateCustomerInternal(customerId, customerDTO);
    }

    // Internal method for actual update logic
    private String updateCustomerInternal(Long customerId, CustomerDTO customerDTO) {
        return customerRepository.findById(customerId)
                .map(c -> {
                    c.setName(customerDTO.getName());
                    c.setPhone(customerDTO.getPhone());
                    c.setAge(customerDTO.getAge());
                    customerRepository.save(c);
                    return "Customer updated successfully";
                })
                .orElse("Customer not found");
    }

    public String createAccountForCustomer(AccountDTO accountDTO) {
        return customerRepository.findById(accountDTO.getCustomerId())
                .map(customer -> {
                    Account account = new Account();
                    account.setAccountType(AccountType.valueOf(accountDTO.getAccountType().toUpperCase()));
                    account.setBalance(accountDTO.getBalance());
                    account.setCustomer(customer);
                    accountRepository.save(account);
                    return "Account created successfully for customer " + customer.getName();
                })
                .orElse("Customer not found");
    }

    // Conversion method for createAccountForCustomer with CreateAccountRequest
    @Override
    public String createAccountForCustomer(CreateAccountRequest request) {
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(request.getCustomerId());
        accountDTO.setAccountType(request.getAccountType());
        accountDTO.setBalance(0.0); // initial balance always zero now
        return createAccountForCustomerInternal(accountDTO);
    }

    // Internal method for actual account creation logic
    private String createAccountForCustomerInternal(AccountDTO accountDTO) {
        return customerRepository.findById(accountDTO.getCustomerId())
                .map(customer -> {
                    Account account = new Account();
                    account.setAccountType(AccountType.valueOf(accountDTO.getAccountType().toUpperCase()));
                    account.setBalance(accountDTO.getBalance());
                    account.setCustomer(customer);
                    accountRepository.save(account);
                    return "Account created successfully for customer " + customer.getName();
                })
                .orElse("Customer not found");
    }

    @Override
    public String deleteCustomer(Long customerId) {
        return customerRepository.findById(customerId).map(c -> {
            accountRepository.deleteAll(accountRepository.findByCustomer(c));
            customerRepository.delete(c);
            return "Customer deleted";
        }).orElse("Customer not found");
    }
}

