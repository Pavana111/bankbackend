package com.example.bank.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bank.dto.AccountDTO;
import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.AdminCreateCustomerRequest;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.CreateCustomerWithAccountResponse;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountType;
import com.example.bank.entity.Customer;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CustomerRepository;

@Service
public class  AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerService customerService;

    private String randomSix(){
        Random r = new Random();
        return String.format("%06d", r.nextInt(1_000_000));
    }

    private String ensureAccountNumber(String requested){
        String candidate = requested;
        if(candidate==null || !candidate.matches("\\d{6}")){
            candidate = randomSix();
        }
        int attempts = 0;
        while(attempts < 5){
            final String test = candidate;
            boolean exists = accountRepository.findAll().stream().anyMatch(a->test.equals(a.getAccountNumber()));
            if(!exists) return candidate;
            candidate = randomSix();
            attempts++;
        }
        return candidate; // fallback
    }

    @Transactional
    public String createAccount(AccountDTO accountDTO) {
        return customerRepository.findById(accountDTO.getCustomerId())
                .map(customer -> {
                    Account account = new Account();
                    account.setAccountType(AccountType.valueOf(accountDTO.getAccountType().toUpperCase()));
                    account.setBalance(accountDTO.getBalance());
                    account.setCustomer(customer);
                    account.setAccountNumber(accountDTO.getAccountNumber());
                    // Read-only fields: always mirror customer profile (ignore DTO supplied values)
                    account.setFirstName(customer.getFirstName());
                    account.setLastName(customer.getLastName());
                    account.setGender(customer.getGender());
                    account.setDateOfBirth(customer.getDateOfBirth());
                    // Editable per-account snapshot fields
                    account.setEmail(accountDTO.getEmail()!=null?accountDTO.getEmail():customer.getEmail());
                    account.setPhone(accountDTO.getPhone()!=null?accountDTO.getPhone():customer.getPhone());
                    account.setAddress(accountDTO.getAddress()!=null?accountDTO.getAddress():customer.getAddress());
                    accountRepository.save(account);
                    return "Account created successfully";
                })
                .orElse("Customer not found");
    }

    // Overloaded method to handle CreateAccountRequest
    @Transactional
    public String createAccount(CreateAccountRequest request) {
        if(request.getCustomerId()==null){
            return "Customer not found"; // UI always supplies existing customerId
        }
        // Enrich customer only if missing fields (do not overwrite existing values)
        customerRepository.findById(request.getCustomerId()).ifPresent(c -> {
            boolean dirty = false;
            if(request.getFirstName()!=null && !request.getFirstName().isBlank() && (c.getFirstName()==null || c.getFirstName().isBlank())){ c.setFirstName(request.getFirstName()); dirty = true; }
            if(request.getLastName()!=null && !request.getLastName().isBlank() && (c.getLastName()==null || c.getLastName().isBlank())){ c.setLastName(request.getLastName()); dirty = true; }
            if(request.getPhone()!=null && !request.getPhone().isBlank() && (c.getPhone()==null || c.getPhone().isBlank())){ c.setPhone(request.getPhone()); dirty = true; }
            if(request.getAddress()!=null && !request.getAddress().isBlank() && (c.getAddress()==null || c.getAddress().isBlank())){ c.setAddress(request.getAddress()); dirty = true; }
            if(request.getGender()!=null && !request.getGender().isBlank() && (c.getGender()==null || c.getGender().isBlank())){ c.setGender(request.getGender()); dirty = true; }
            if(request.getDateOfBirth()!=null && !request.getDateOfBirth().isBlank() && c.getDateOfBirth()==null){
                try { c.setDateOfBirth(LocalDate.parse(request.getDateOfBirth())); dirty = true; } catch(Exception ignored){}
            }
            if(dirty){
                if((c.getName()==null || c.getName().isBlank()) && (c.getFirstName()!=null || c.getLastName()!=null)){
                    String combined = ((c.getFirstName()==null?"":c.getFirstName()) + " " + (c.getLastName()==null?"":c.getLastName())).trim();
                    c.setName(combined);
                }
                customerRepository.save(c);
            }
        });
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(request.getCustomerId());
        accountDTO.setAccountType(request.getAccountType());
        accountDTO.setBalance(0.0); // initialize to zero
        accountDTO.setAccountNumber(ensureAccountNumber(null));
        // Only per-account editable snapshot fields
        accountDTO.setEmail(request.getEmail());
        accountDTO.setPhone(request.getPhone());
        accountDTO.setAddress(request.getAddress());
        return createAccount(accountDTO);
    }

    private AccountDTO toDTO(Account a){
        AccountDTO dto = new AccountDTO();
        dto.setAccountId(a.getAccountId());
        dto.setAccountNumber(a.getAccountNumber());
        dto.setAccountType(a.getAccountType().name());
        dto.setBalance(a.getBalance());
        dto.setCustomerId(a.getCustomer().getId());
        // Always source read-only profile fields from customer
        if(a.getCustomer().getFirstName()!=null) dto.setFirstName(a.getCustomer().getFirstName());
        if(a.getCustomer().getLastName()!=null) dto.setLastName(a.getCustomer().getLastName());
        if(a.getCustomer().getDateOfBirth()!=null) dto.setDateOfBirth(a.getCustomer().getDateOfBirth().toString());
        if(a.getCustomer().getGender()!=null) dto.setGender(a.getCustomer().getGender());
        // Per-account editable snapshot fields
        if(a.getEmail()!=null) dto.setEmail(a.getEmail());
        if(a.getPhone()!=null) dto.setPhone(a.getPhone());
        if(a.getAddress()!=null) dto.setAddress(a.getAddress());
        return dto;
    }

    public AccountDTO getAccountAsDTO(Long accountId) {
        return accountRepository.findById(accountId).map(this::toDTO).orElse(null);
    }

    public AccountResponse getAccount(Long accountId) {
        AccountDTO dto = getAccountAsDTO(accountId);
        if (dto == null) return null;
        return toResponse(dto);
    }

    private AccountResponse toResponse(AccountDTO dto){
        AccountResponse response = new AccountResponse();
        response.setAccountId(dto.getAccountId());
        response.setAccountNumber(dto.getAccountNumber());
        response.setAccountType(dto.getAccountType());
        response.setBalance(dto.getBalance());
        response.setCustomerId(dto.getCustomerId());
        response.setFirstName(dto.getFirstName());
        response.setLastName(dto.getLastName());
        response.setEmail(dto.getEmail());
        response.setPhone(dto.getPhone());
        response.setAddress(dto.getAddress());
        response.setDateOfBirth(dto.getDateOfBirth());
        response.setGender(dto.getGender());
        return response;
    }

    public double calculateInterest(Long accountId) {
        return accountRepository.findById(accountId)
                .map(a -> {
                    if (a.getAccountType() == AccountType.SAVINGS) {
                        return a.getBalance() * 0.04; // 4% interest
                    } else {
                        return a.getBalance() * 0.02; // 2% for current
                    }
                })
                .orElse(0.0);
    }

    public List<AccountResponse> getAccountsForCustomer(Long customerId){
        return customerRepository.findById(customerId)
                .map(customer -> accountRepository.findByCustomer(customer).stream()
                        .map(this::toDTO)
                        .map(this::toResponse)
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }

    // Update only the per-account editable snapshot fields (email, phone, address)
    @Transactional
    public AccountResponse updateAccountSnapshot(Long accountId, AccountDTO update){
        return accountRepository.findById(accountId)
                .map(acc -> {
                    if(update.getEmail()!=null) acc.setEmail(update.getEmail());
                    if(update.getPhone()!=null) acc.setPhone(update.getPhone());
                    if(update.getAddress()!=null) acc.setAddress(update.getAddress());
                    accountRepository.save(acc);
                    return toResponse(toDTO(acc));
                }).orElse(null);
    }

    // New: lookup by account number for transfer convenience
    public AccountResponse getByAccountNumber(String accountNumber){
        if(accountNumber==null || !accountNumber.matches("\\d{6}")) return null;
        return accountRepository.findByAccountNumber(accountNumber).map(this::toDTO).map(this::toResponse).orElse(null);
    }

    @Transactional
    public AccountResponse createAccountReturn(CreateAccountRequest request){
        String msg = createAccount(request);
        if(!"Account created successfully".equals(msg)) return null;
        if(request.getCustomerId()==null) return null;
        try {
            var optCustomer = customerRepository.findById(request.getCustomerId());
            if(optCustomer.isEmpty()) return null;
            return optCustomer.map(c -> accountRepository.findByCustomer(c).stream()
                    .filter(a -> a.getAccountType() == AccountType.valueOf(request.getAccountType().toUpperCase()))
                    .max((a,b)-> Long.compare(a.getAccountId(), b.getAccountId()))
                    .map(this::toDTO)
                    .map(this::toResponse)
                    .orElse(null)).orElse(null);
        } catch (Exception e){
            return null;
        }
    }

    public List<AccountResponse> getAllMinimal(){
        return accountRepository.findAll().stream().map(a -> {
            AccountResponse r = new AccountResponse();
            r.setAccountId(a.getAccountId());
            r.setAccountNumber(a.getAccountNumber());
            r.setAccountType(a.getAccountType().name());
            r.setBalance(a.getBalance());
            r.setCustomerId(a.getCustomer().getId());
            return r;
        }).toList();
    }

    @Transactional
    public CreateCustomerWithAccountResponse createCustomerWithAccount(AdminCreateCustomerRequest req){
        // validations mirroring previous controller logic
        if(req.getFirstName()==null || req.getFirstName().length()<2 || req.getLastName()==null || req.getLastName().length()<2){
            throw new IllegalArgumentException("Invalid name");
        }
        if(req.getEmail()==null || req.getEmail().isBlank()){
            throw new IllegalArgumentException("Email required");
        }
        if(req.getPassword()==null || req.getPassword().length()<6){
            throw new IllegalArgumentException("Password too short");
        }
        if(req.getAccountType()==null || req.getAccountType().isBlank()){
            throw new IllegalArgumentException("Account type required");
        }
        // create customer using existing customerService logic (handles password encoding & uniqueness)
        Customer c = customerService.adminCreateCustomer(req.getFirstName(), req.getLastName(), req.getEmail().toLowerCase(),
                req.getPassword(), req.getPhone(), req.getGender(), req.getDateOfBirth(), req.getAddress());
        // build account DTO and create
        AccountDTO acct = new AccountDTO();
        acct.setCustomerId(c.getId());
        acct.setAccountType(AccountType.valueOf(req.getAccountType().toUpperCase()).name());
        acct.setBalance(0.0);
        acct.setEmail(req.getEmail());
        acct.setPhone(req.getPhone());
        acct.setAddress(req.getAddress());
        acct.setAccountNumber(ensureAccountNumber(null));
        String msg = createAccount(acct);
        AccountResponse created = null;
        if("Account created successfully".equals(msg)){
            created = accountRepository.findByCustomer(c).stream()
                    .filter(a -> a.getAccountType()==AccountType.valueOf(req.getAccountType().toUpperCase()))
                    .reduce((a,b)-> b).map(this::toDTO).map(this::toResponse).orElse(null);
        }
        return new CreateCustomerWithAccountResponse(c.getId(), created);
    }
}

