package com.example.bank.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bank.dto.AdminCreateCustomerRequest;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.CreateCustomerWithAccountResponse;
import com.example.bank.dto.CustomerResponse;
import com.example.bank.dto.UpdateCustomerRequest;
import com.example.bank.service.AccountService;
import com.example.bank.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;
    @Autowired
    private AccountService accountService;

    // View all customers
    @GetMapping("/customers")
    public List<CustomerResponse> getAllCustomers() {
        return adminService.getAllCustomers();
    }

    // Update customer details
    @PutMapping("/customers/{customerId}/update")
    public String updateCustomer(@PathVariable Long customerId, @RequestBody UpdateCustomerRequest request) {
        return adminService.updateCustomer(customerId, request);
    }

    // Create account for existing customer
    @PostMapping("/create-account")
    public String createAccountForCustomer(@RequestBody CreateAccountRequest request) {
        return adminService.createAccountForCustomer(request);
    }

    // Retain original create-with-account logic (omitting business logic move since service method not present)
    @PostMapping("/customers/create-with-account")
    public ResponseEntity<?> createCustomerWithAccount(@RequestBody AdminCreateCustomerRequest req){
        try {
            CreateCustomerWithAccountResponse resp = accountService.createCustomerWithAccount(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e){
            return ResponseEntity.internalServerError().body("Server error");
        }
    }

    @DeleteMapping("/customers/{customerId}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long customerId){
        String result = adminService.deleteCustomer(customerId);
        if("Customer deleted".equals(result)) return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
}

