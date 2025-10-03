package com.example.bank.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.CustomerResponse;
import com.example.bank.dto.UpdateCustomerRequest;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountType;
import com.example.bank.entity.Customer;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock CustomerRepository customerRepository;
    @Mock AccountRepository accountRepository;
    @InjectMocks AdminServiceImpl adminService;

    private Customer customer;

    @BeforeEach
    void init(){
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("123");
        customer.setAge(30);
    }

    @Test
    void getAllCustomers_mapsToResponse(){
        when(customerRepository.findAll()).thenReturn(List.of(customer));
        List<CustomerResponse> list = adminService.getAllCustomers();
        assertEquals(1, list.size());
        assertEquals("John Doe", list.get(0).getName());
        assertEquals("john@example.com", list.get(0).getEmail());
    }

    @Test
    void updateCustomer_success(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv->inv.getArgument(0));
        UpdateCustomerRequest req = new UpdateCustomerRequest();
        req.setName("Jane Doe");
        req.setPhone("456");
        req.setAge(31);
        String msg = adminService.updateCustomer(1L, req);
        assertEquals("Customer updated successfully", msg);
        assertEquals("Jane Doe", customer.getName());
        assertEquals("456", customer.getPhone());
        assertEquals(31, customer.getAge());
    }

    @Test
    void updateCustomer_notFound(){
        when(customerRepository.findById(2L)).thenReturn(Optional.empty());
        String msg = adminService.updateCustomer(2L, new UpdateCustomerRequest());
        assertEquals("Customer not found", msg);
    }

    @Test
    void createAccountForCustomer_success(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv->inv.getArgument(0));
        CreateAccountRequest req = new CreateAccountRequest();
        req.setCustomerId(1L);
        req.setAccountType("SAVINGS");
        String msg = adminService.createAccountForCustomer(req);
        assertTrue(msg.startsWith("Account created successfully"));
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        assertEquals(AccountType.SAVINGS, captor.getValue().getAccountType());
        assertEquals(0.0, captor.getValue().getBalance());
    }

    @Test
    void createAccountForCustomer_customerNotFound(){
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        CreateAccountRequest req = new CreateAccountRequest();
        req.setCustomerId(1L);
        req.setAccountType("SAVINGS");
        String msg = adminService.createAccountForCustomer(req);
        assertEquals("Customer not found", msg);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccountForCustomer_invalidAccountTypeThrows(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        CreateAccountRequest req = new CreateAccountRequest();
        req.setCustomerId(1L);
        req.setAccountType("INVALID_TYPE");
        assertThrows(IllegalArgumentException.class, () -> adminService.createAccountForCustomer(req));
    }
}
