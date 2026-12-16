package com.logistream.service;
import com.logistream.model.Customer;
import java.util.Optional;
public class AuthenticationService {
    private final CustomerService customerService;
    public AuthenticationService(CustomerService customerService){this.customerService=customerService;}
    public Optional<Customer> authenticateCustomer(String email,String password){return customerService.login(email,password);}
}
