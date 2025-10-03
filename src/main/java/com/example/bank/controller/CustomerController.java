package com.example.bank.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bank.dto.AccountBalanceResponse;
import com.example.bank.dto.CustomerDTO;
import com.example.bank.dto.LoginRequest;
import com.example.bank.dto.LoginResponse;
import com.example.bank.dto.RegisterRequest;
import com.example.bank.dto.UpdateProfileRequest;
import com.example.bank.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // Register a new customer
    @PostMapping("/register")
    public ResponseEntity<String> registerCustomer(@RequestBody RegisterRequest request) {
        String msg = customerService.registerCustomer(request);
        if("Customer registered successfully".equals(msg)) {
            return ResponseEntity.status(HttpStatus.CREATED).body(msg);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(msg);
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = customerService.login(request);
        if("Login successful".equals(response.getMessage())) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // Update profile
    @PutMapping("/{customerId}/update")
    public String updateProfile(@PathVariable Long customerId, @RequestBody UpdateProfileRequest request) {
        return customerService.updateProfile(customerId, request);
    }

    // View all accounts balance
    @GetMapping("/{customerId}/balance")
    public List<AccountBalanceResponse> getBalances(@PathVariable Long customerId) {
        return customerService.getBalances(customerId);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable Long customerId){
        CustomerDTO dto = customerService.getCustomer(customerId);
        return dto==null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @GetMapping
    public List<CustomerDTO> getAll(){
        return customerService.getAllCustomers();
    }
}

