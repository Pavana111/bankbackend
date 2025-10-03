package com.example.bank.controller;

import com.example.bank.dto.*;
import com.example.bank.entity.AccountType;
import com.example.bank.entity.Customer;
import com.example.bank.service.AccountService;
import com.example.bank.service.AdminService;
import com.example.bank.service.CustomerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AdminController.class)
class AdminControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean AdminService adminService;
    @MockBean CustomerService customerService;
    @MockBean AccountService accountService;
    @Autowired ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/admin/customers returns list")
    void testsGetAllCustomers() throws Exception {
        CustomerResponse cr = new CustomerResponse();
        cr.setId(1L); cr.setName("John Doe"); cr.setEmail("john@example.com"); cr.setPhone("123"); cr.setAge(30);
        when(adminService.getAllCustomers()).thenReturn(List.of(cr));
        mockMvc.perform(get("/api/admin/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].email").value("john@example.com"));
    }

    @Test
    void testsUpdateCustomerSuccess() throws Exception {
        UpdateCustomerRequest req = new UpdateCustomerRequest();
        req.setName("Jane"); req.setPhone("456"); req.setAge(31);
        when(adminService.updateCustomer(eq(1L), any(UpdateCustomerRequest.class))).thenReturn("Customer updated successfully");
        mockMvc.perform(put("/api/admin/customers/1/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer updated successfully"));
    }

    @Test
    void testsCreateCustomerWithAccount() throws Exception {
        AdminCreateCustomerRequest req = new AdminCreateCustomerRequest();
        req.setFirstName("Alice"); req.setLastName("Blue"); req.setEmail("alice@example.com"); req.setPassword("secret1");
        req.setAccountType("SAVINGS"); req.setPhone("111"); req.setGender("F"); req.setAddress("Addr");
        Customer saved = new Customer(); saved.setId(10L); saved.setEmail("alice@example.com");
        AccountResponse ar = new AccountResponse(); ar.setAccountId(5L); ar.setAccountType(AccountType.SAVINGS.name()); ar.setAccountNumber("123456"); ar.setBalance(0.0); ar.setCustomerId(10L);
        when(customerService.adminCreateCustomer(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(saved);
        when(accountService.createAccount(any(AccountDTO.class))).thenReturn("Account created successfully");
        when(accountService.getAccountsForCustomer(10L)).thenReturn(List.of(ar));
        mockMvc.perform(post("/api/admin/customers/create-with-account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(10L))
                .andExpect(jsonPath("$.initialAccount.accountNumber").value("123456"));
    }

    @Test
    void testsCreateCustomerWithAccountValidationFailure() throws Exception {
        AdminCreateCustomerRequest req = new AdminCreateCustomerRequest();
        req.setFirstName("A"); req.setLastName("B"); // too short firstName
        req.setEmail("bad@example.com"); req.setPassword("short"); req.setAccountType("SAVINGS");
        // Will fail name length rule
        mockMvc.perform(post("/api/admin/customers/create-with-account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
