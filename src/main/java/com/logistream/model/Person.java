package com.logistream.model;

import com.logistream.common.Validation;

public abstract class Person {
    private final String name;
    private final String phone;
    protected Person(String name, String phone) {
        this.name = Validation.required(name, "Name");
        this.phone = Validation.required(phone, "Phone");
    }
    public String getName() { return name; }
    public String getPhone() { return phone; }
}
