package com.logistream.service;

import com.logistream.common.IdGenerator;
import com.logistream.common.AppLogger;
import com.logistream.model.Customer;
import com.logistream.repository.CustomerRepository;
import java.util.Optional;

public class CustomerService {
    private final CustomerRepository repository;
    public CustomerService(CustomerRepository repository){this.repository=repository;}
    public Customer register(String name,String email,String phone,String password){
        if(repository.findByEmail(email).isPresent())throw new IllegalArgumentException("An account with this email already exists.");
        Customer saved=repository.save(new Customer(IdGenerator.next(),name,email,phone,password));AppLogger.log("Customer registered: "+saved.getId());return saved;
    }
    public Optional<Customer> login(String email,String password){
        return repository.findByEmail(email).filter(c->c.getPassword().equals(password));
    }
}
