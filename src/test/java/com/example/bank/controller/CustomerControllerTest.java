package com.example.bank.controller;

import com.example.bank.dto.*;
import com.example.bank.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CustomerController.class)
class CustomerControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean CustomerService customerService;
    @Autowired ObjectMapper objectMapper;

    @Test
    void testsRegisterCustomer() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("user@example.com"); req.setPassword("pass123");
        when(customerService.registerCustomer(any(RegisterRequest.class))).thenReturn("Customer registered successfully");
        mockMvc.perform(post("/api/customers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Customer registered successfully"));
    }

    @Test
    void testsLoginSuccess() throws Exception {
        LoginResponse resp = new LoginResponse();
        resp.setMessage("Login successful"); resp.setCustomerId(1L); resp.setEmail("user@example.com");
        when(customerService.login(any(LoginRequest.class))).thenReturn(resp);
        LoginRequest req = new LoginRequest(); req.setEmail("user@example.com"); req.setPassword("pass123");
        mockMvc.perform(post("/api/customers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1L));
    }

    @Test
    void testsLoginUnauthorized() throws Exception {
        LoginResponse resp = new LoginResponse(); resp.setMessage("Invalid credentials");
        when(customerService.login(any(LoginRequest.class))).thenReturn(resp);
        LoginRequest req = new LoginRequest(); req.setEmail("bad@example.com"); req.setPassword("x");
        mockMvc.perform(post("/api/customers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testsUpdateProfile() throws Exception {
        when(customerService.updateProfile(eq(1L), any(UpdateProfileRequest.class))).thenReturn("Profile updated successfully");
        UpdateProfileRequest req = new UpdateProfileRequest(); req.setPhone("456");
        mockMvc.perform(put("/api/customers/1/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("Profile updated successfully"));
    }

    @Test
    void testsGetBalances() throws Exception {
        AccountBalanceResponse abr = new AccountBalanceResponse(); abr.setAccountType("SAVINGS"); abr.setBalance(10.0);
        when(customerService.getBalances(1L)).thenReturn(List.of(abr));
        mockMvc.perform(get("/api/customers/1/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountType").value("SAVINGS"));
    }

    @Test
    void testsGetCustomerFound() throws Exception {
        CustomerDTO dto = new CustomerDTO(); dto.setId(1L); dto.setEmail("user@example.com");
        when(customerService.getCustomer(1L)).thenReturn(dto);
        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void testsGetCustomerNotFound() throws Exception {
        when(customerService.getCustomer(2L)).thenReturn(null);
        mockMvc.perform(get("/api/customers/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testsGetAllCustomers() throws Exception {
        CustomerDTO dto = new CustomerDTO(); dto.setId(1L); dto.setEmail("user@example.com");
        when(customerService.getAllCustomers()).thenReturn(List.of(dto));
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("user@example.com"));
    }
}
