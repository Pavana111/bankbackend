package com.example.bank.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.bank.dto.AccountBalanceResponse;
import com.example.bank.dto.CustomerDTO;
import com.example.bank.dto.LoginRequest;
import com.example.bank.dto.LoginResponse;
import com.example.bank.dto.RegisterRequest;
import com.example.bank.dto.UpdateProfileRequest;
import com.example.bank.entity.Customer;
import com.example.bank.repository.CustomerRepository;

@Service
public class  CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Register using RegisterRequest (enforces password present)
    public String registerCustomer(RegisterRequest request) {
        if(request.getEmail()==null || request.getEmail().isBlank() || request.getPassword()==null || request.getPassword().isBlank()){
            return "Email and password required";
        }
        if(customerRepository.findByEmail(request.getEmail()).isPresent()){
            return "Email already registered";
        }
        Customer customer = new Customer();
        // legacy combined name fallback
        String combined = request.getName();
        if(combined==null || combined.isBlank()){
            combined = (request.getFirstName()==null?"":request.getFirstName()) + " " + (request.getLastName()==null?"":request.getLastName());
        }
        customer.setName(combined.trim());
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAge(request.getAge());
        customer.setAddress(request.getAddress());
        if(request.getDateOfBirth()!=null && !request.getDateOfBirth().isBlank()){
            try { customer.setDateOfBirth(LocalDate.parse(request.getDateOfBirth())); } catch(Exception ignored){}
        }
        customer.setGender(request.getGender());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customerRepository.save(customer);
        return "Customer registered successfully";
    }

    // Login now returns LoginResponse containing customerId when successful
    public LoginResponse login(LoginRequest request) {
        LoginResponse resp = new LoginResponse();
        return customerRepository.findByEmail(request.getEmail())
                .filter(c -> passwordEncoder.matches(request.getPassword(), c.getPassword()))
                .map(c -> {
                    resp.setCustomerId(c.getId());
                    resp.setEmail(c.getEmail());
                    resp.setMessage("Login successful");
                    return resp;
                })
                .orElseGet(() -> {
                    resp.setMessage("Invalid credentials");
                    return resp;
                });
    }

    // Update profile (no password change here)
    public String updateProfile(Long customerId, UpdateProfileRequest request) {
        return customerRepository.findById(customerId)
                .map(c -> {
                    if(request.getName()!=null) c.setName(request.getName());
                    if(request.getFirstName()!=null) c.setFirstName(request.getFirstName());
                    if(request.getLastName()!=null) c.setLastName(request.getLastName());
                    if(request.getPhone()!=null) c.setPhone(request.getPhone());
                    if(request.getAge()!=null) c.setAge(request.getAge()); // only overwrite if provided
                    if(request.getAddress()!=null) c.setAddress(request.getAddress());
                    if(request.getDateOfBirth()!=null){
                        try { c.setDateOfBirth(LocalDate.parse(request.getDateOfBirth())); } catch(Exception ignored){}
                    }
                    if(request.getGender()!=null) c.setGender(request.getGender());
                    if(request.getProfileImageBase64()!=null) c.setProfileImageBase64(request.getProfileImageBase64());
                    if(request.getNewPassword()!=null && !request.getNewPassword().isBlank()) {
                        c.setPassword(passwordEncoder.encode(request.getNewPassword()));
                    }
                    // keep legacy combined name in sync if first/last changed and name not explicitly provided
                    if(request.getName()==null && (request.getFirstName()!=null || request.getLastName()!=null)){
                        String combined = ((c.getFirstName()==null?"":c.getFirstName()) + " " + (c.getLastName()==null?"":c.getLastName())).trim();
                        if(!combined.isBlank()) c.setName(combined);
                    }
                    customerRepository.save(c);
                    return "Profile updated successfully";
                })
                .orElse("Customer not found");
    }

    public List<AccountBalanceResponse> getBalances(Long customerId) {
        return customerRepository.findById(customerId)
                .map(c -> c.getAccounts()==null ? List.<AccountBalanceResponse>of() : c.getAccounts().stream()
                        .map(a -> {
                            AccountBalanceResponse response = new AccountBalanceResponse();
                            response.setAccountType(a.getAccountType().name());
                            response.setBalance(a.getBalance());
                            return response;
                        })
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }

    public CustomerDTO getCustomer(Long id){
        return customerRepository.findById(id)
                .map(c -> {
                    CustomerDTO dto = new CustomerDTO();
                    dto.setId(c.getId());
                    dto.setName(c.getName());
                    dto.setFirstName(c.getFirstName());
                    dto.setLastName(c.getLastName());
                    dto.setEmail(c.getEmail());
                    dto.setPhone(c.getPhone());
                    dto.setAge(c.getAge());
                    dto.setAddress(c.getAddress());
                    dto.setGender(c.getGender());
                    if(c.getDateOfBirth()!=null) dto.setDateOfBirth(c.getDateOfBirth().toString());
                    dto.setProfileImageBase64(c.getProfileImageBase64());
                    return dto;
                }).orElse(null);
    }

    public List<CustomerDTO> getAllCustomers(){
        return customerRepository.findAll().stream()
                .map(c -> {
                    CustomerDTO dto = new CustomerDTO();
                    dto.setId(c.getId());
                    dto.setName(c.getName());
                    dto.setFirstName(c.getFirstName());
                    dto.setLastName(c.getLastName());
                    dto.setEmail(c.getEmail());
                    dto.setPhone(c.getPhone());
                    dto.setAge(c.getAge());
                    dto.setAddress(c.getAddress());
                    dto.setGender(c.getGender());
                    if(c.getDateOfBirth()!=null) dto.setDateOfBirth(c.getDateOfBirth().toString());
                    dto.setProfileImageBase64(c.getProfileImageBase64());
                    return dto;
                }).collect(Collectors.toList());
    }

    public Customer createCustomerInternal(String firstName, String lastName, String email, String rawPassword, String phone,
                                           String gender, String dateOfBirth, String address){
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        String combined = ((firstName==null?"":firstName)+" "+(lastName==null?"":lastName)).trim();
        customer.setName(combined.isBlank()?null:combined);
        customer.setEmail(email);
        customer.setPhone(phone);
        if(dateOfBirth!=null && !dateOfBirth.isBlank()){
            try { customer.setDateOfBirth(LocalDate.parse(dateOfBirth)); } catch(Exception ignored){}
        }
        customer.setGender(gender);
        customer.setAddress(address);
        customer.setPassword(passwordEncoder.encode(rawPassword));
        return customerRepository.save(customer);
    }

    /** Admin creation: returns the saved customer. Account creation handled separately */
    public Customer adminCreateCustomer(String firstName,String lastName,String email,String password,String phone,String gender,String dateOfBirth,String address){
        if(email==null || email.isBlank() || password==null || password.isBlank()){
            throw new IllegalArgumentException("Email and password required");
        }
        if(customerRepository.findByEmail(email).isPresent()){
            throw new IllegalStateException("Email already registered");
        }
        return createCustomerInternal(firstName,lastName,email,password,phone,gender,dateOfBirth,address);
    }
}


