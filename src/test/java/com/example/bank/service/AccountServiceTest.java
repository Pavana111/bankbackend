package com.example.bank.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import com.example.bank.dto.AccountDTO;
import com.example.bank.dto.AccountResponse;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountType;
import com.example.bank.entity.Customer;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock CustomerRepository customerRepository;
    @InjectMocks AccountService accountService;

    private Customer customer;

    @BeforeEach
    void setup(){
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john@example.com");
        customer.setGender("M");
        customer.setPhone("123");
        customer.setAddress("Addr");
        customer.setDateOfBirth(LocalDate.of(1990,1,1));
    }

    @Test
    void createAccount_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        AccountDTO dto = new AccountDTO();
        dto.setCustomerId(1L);
        dto.setAccountType("SAVINGS");
        dto.setBalance(0.0);
        dto.setAccountNumber("123456");
        String msg = accountService.createAccount(dto);

        assertEquals("Account created successfully", msg);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();
        assertEquals(AccountType.SAVINGS, saved.getAccountType());
        assertEquals(0.0, saved.getBalance());
        assertEquals("123456", saved.getAccountNumber());
        assertEquals("John", saved.getFirstName());
    }

    @Test
    void createAccount_customerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        AccountDTO dto = new AccountDTO();
        dto.setCustomerId(1L);
        dto.setAccountType("SAVINGS");
        String msg = accountService.createAccount(dto);
        assertEquals("Customer not found", msg);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_viaCreateAccountRequest_generatesSixDigitNumberAndZeroBalance(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        // ensure uniqueness checks see empty list
        when(accountRepository.findAll()).thenReturn(List.of());
        // capture saved entity
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);

        com.example.bank.dto.CreateAccountRequest req = new com.example.bank.dto.CreateAccountRequest();
        req.setCustomerId(1L);
        req.setAccountType("SAVINGS");
        req.setFirstName("John"); // should be ignored for snapshot read-only fields
        String msg = accountService.createAccount(req);
        assertEquals("Account created successfully", msg);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();
        assertNotNull(saved.getAccountNumber());
        assertTrue(saved.getAccountNumber().matches("\\d{6}"));
        assertEquals(0.0, saved.getBalance());
        assertEquals("John", saved.getFirstName());
    }

    @Test
    void getAccount_found(){
        Account account = new Account();
        account.setAccountId(5L);
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(50.0);
        account.setCustomer(customer);
        account.setAccountNumber("999999");
        account.setFirstName(customer.getFirstName());
        account.setLastName(customer.getLastName());
        when(accountRepository.findById(5L)).thenReturn(Optional.of(account));

        AccountResponse resp = accountService.getAccount(5L);
        assertNotNull(resp);
        assertEquals(5L, resp.getAccountId());
        assertEquals(50.0, resp.getBalance());
        assertEquals("SAVINGS", resp.getAccountType());
    }

    @Test
    void getAccount_notFound(){
        when(accountRepository.findById(5L)).thenReturn(Optional.empty());
        assertNull(accountService.getAccount(5L));
    }

    @Test
    void calculateInterest_savings(){
        Account a = new Account(); a.setAccountType(AccountType.SAVINGS); a.setBalance(1000); a.setCustomer(customer);
        when(accountRepository.findById(10L)).thenReturn(Optional.of(a));
        double interest = accountService.calculateInterest(10L);
        assertEquals(40.0, interest, 0.001);
    }

    @Test
    void calculateInterest_current(){
        Account a = new Account(); a.setAccountType(AccountType.CURRENT); a.setBalance(1000); a.setCustomer(customer);
        when(accountRepository.findById(10L)).thenReturn(Optional.of(a));
        double interest = accountService.calculateInterest(10L);
        assertEquals(20.0, interest, 0.001);
    }

    @Test
    void updateAccountSnapshot_updatesEditableFields(){
        Account a = new Account(); a.setAccountId(2L); a.setAccountType(AccountType.SAVINGS); a.setBalance(0); a.setCustomer(customer);
        when(accountRepository.findById(2L)).thenReturn(Optional.of(a));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountDTO update = new AccountDTO();
        update.setEmail("new@example.com");
        update.setPhone("456");
        update.setAddress("New Addr");

        AccountResponse resp = accountService.updateAccountSnapshot(2L, update);
        assertNotNull(resp);
        assertEquals("new@example.com", resp.getEmail());
        assertEquals("456", resp.getPhone());
        assertEquals("New Addr", resp.getAddress());
    }

    @Test
    void updateAccountSnapshot_notFound(){
        when(accountRepository.findById(2L)).thenReturn(Optional.empty());
        assertNull(accountService.updateAccountSnapshot(2L, new AccountDTO()));
    }

    @Test
    void getAccountsForCustomer_returnsList(){
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        Account a1 = new Account(); a1.setAccountId(1L); a1.setAccountType(AccountType.SAVINGS); a1.setBalance(10); a1.setCustomer(customer); a1.setAccountNumber("111111");
        a1.setFirstName(customer.getFirstName()); a1.setLastName(customer.getLastName());
        Account a2 = new Account(); a2.setAccountId(2L); a2.setAccountType(AccountType.CURRENT); a2.setBalance(20); a2.setCustomer(customer); a2.setAccountNumber("222222");
        a2.setFirstName(customer.getFirstName()); a2.setLastName(customer.getLastName());
        when(accountRepository.findByCustomer(customer)).thenReturn(List.of(a1,a2));
        var list = accountService.getAccountsForCustomer(1L);
        assertEquals(2, list.size());
        assertEquals("SAVINGS", list.get(0).getAccountType());
        assertEquals("CURRENT", list.get(1).getAccountType());
    }

    @Test
    void getByAccountNumber_found(){
        Account acc = new Account(); acc.setAccountId(3L); acc.setAccountType(AccountType.SAVINGS); acc.setBalance(5); acc.setCustomer(customer); acc.setAccountNumber("333333"); acc.setFirstName(customer.getFirstName()); acc.setLastName(customer.getLastName());
        when(accountRepository.findByAccountNumber("333333")).thenReturn(Optional.of(acc));
        AccountResponse resp = accountService.getByAccountNumber("333333");
        assertNotNull(resp);
        assertEquals("333333", resp.getAccountNumber());
    }

    @Test
    void getByAccountNumber_invalidPatternReturnsNull(){
        assertNull(accountService.getByAccountNumber("abc12"));
    }

    @Test
    void getByAccountNumber_notFound(){
        when(accountRepository.findByAccountNumber("444444")).thenReturn(Optional.empty());
        assertNull(accountService.getByAccountNumber("444444"));
    }
}
