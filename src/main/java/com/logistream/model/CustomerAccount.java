package com.logistream.model;
public class CustomerAccount {
    private final Customer customer; private boolean active=true;
    public CustomerAccount(Customer customer){this.customer=customer;}
    public Customer getCustomer(){return customer;} public boolean isActive(){return active;}
    public void deactivate(){active=false;}
}
