package com.example.bank.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import com.example.bank.dto.AccountBalanceResponse;
import com.example.bank.dto.CustomerDTO;
import com.example.bank.dto.LoginRequest;
import com.example.bank.dto.RegisterRequest;
import com.example.bank.dto.UpdateProfileRequest;
import com.example.bank.entity.Customer;
import com.example.bank.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer existing;

    @BeforeEach
    void setUp(){
        existing = new Customer();
        existing.setId(1L);
        existing.setEmail("john@example.com");
        existing.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("secret"));
        existing.setFirstName("John");
        existing.setLastName("Doe");
        existing.setName("John Doe");
        existing.setPhone("123");
        existing.setGender("M");
        existing.setAddress("Addr");
        existing.setDateOfBirth(LocalDate.of(1990,1,1));
    }

    @Test
    void registerCustomer_success(){
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@example.com");
        req.setPassword("pass123");
        req.setFirstName("Jane");
        req.setLastName("Roe");

        when(customerRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv->inv.getArgument(0));

        String result = customerService.registerCustomer(req);
        assertEquals("Customer registered successfully", result);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(captor.capture());
        Customer saved = captor.getValue();
        assertEquals("new@example.com", saved.getEmail());
        assertNotNull(saved.getPassword());
        assertTrue(saved.getPassword().startsWith("$2")); // bcrypt hash
    }

    @Test
    void registerCustomer_duplicateEmail(){
        RegisterRequest req = new RegisterRequest();
        req.setEmail("john@example.com");
        req.setPassword("pass123");

        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existing));
        String result = customerService.registerCustomer(req);
        assertEquals("Email already registered", result);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void registerCustomer_missingFields(){
        RegisterRequest req = new RegisterRequest();
        req.setEmail(null);
        req.setPassword("");
        String result = customerService.registerCustomer(req);
        assertEquals("Email and password required", result);
    }

    @Test
    void login_success(){
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existing));
        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("secret");
        var resp = customerService.login(req);
        assertEquals("Login successful", resp.getMessage());
        assertEquals(1L, resp.getCustomerId());
    }

    @Test
    void login_invalid(){
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existing));
        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("wrong");
        var resp = customerService.login(req);
        assertEquals("Invalid credentials", resp.getMessage());
    }

    @Test
    void updateProfile_successPartial(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv->inv.getArgument(0));

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setPhone("456");
        req.setAddress("New Address");
        req.setNewPassword("newpass");

        String result = customerService.updateProfile(1L, req);
        assertEquals("Profile updated successfully", result);
        assertEquals("456", existing.getPhone());
        assertEquals("New Address", existing.getAddress());
        assertTrue(existing.getPassword().startsWith("$2"));
    }

    @Test
    void updateProfile_notFound(){
        when(customerRepository.findById(2L)).thenReturn(Optional.empty());
        String result = customerService.updateProfile(2L, new UpdateProfileRequest());
        assertEquals("Customer not found", result);
    }

    @Test
    void getCustomer_found(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        CustomerDTO dto = customerService.getCustomer(1L);
        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals("john@example.com", dto.getEmail());
    }

    @Test
    void getCustomer_notFound(){
        when(customerRepository.findById(2L)).thenReturn(Optional.empty());
        assertNull(customerService.getCustomer(2L));
    }

    @Test
    void getAllCustomers_returnsList(){
        when(customerRepository.findAll()).thenReturn(List.of(existing));
        var list = customerService.getAllCustomers();
        assertEquals(1, list.size());
        assertEquals("john@example.com", list.get(0).getEmail());
    }

    @Test
    void getBalances_noAccounts(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        existing.setAccounts(null);
        List<AccountBalanceResponse> list = customerService.getBalances(1L);
        assertEquals(0, list.size());
    }

    @Test
    void adminCreateCustomer_success(){
        when(customerRepository.findByEmail("newadmin@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv-> { Customer c = inv.getArgument(0); c.setId(5L); return c; });
        Customer c = customerService.adminCreateCustomer("A","B","newadmin@example.com","pwd","123","M",null,"Addr");
        assertNotNull(c.getId());
        assertEquals("newadmin@example.com", c.getEmail());
    }

    @Test
    void adminCreateCustomer_duplicate(){
        when(customerRepository.findByEmail("dup@example.com")).thenReturn(Optional.of(existing));
        assertThrows(IllegalStateException.class, () -> customerService.adminCreateCustomer("A","B","dup@example.com","pwd","123","M",null,"Addr"));
    }
}
