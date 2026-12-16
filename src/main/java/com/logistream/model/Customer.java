package com.logistream.model;

import com.logistream.common.Identifiable;
import com.logistream.common.Validation;

public class Customer extends Person implements Identifiable {
    private final long id;
    private final String email;
    private final String password;
    public Customer(long id, String name, String email, String phone, String password) {
        super(name, phone);
        this.id = id;
        this.email = Validation.email(email);
        this.password = Validation.required(password, "Password");
    }
    public long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    @Override public String toString() { return id + " | " + getName() + " | " + email + " | " + getPhone(); }
}
