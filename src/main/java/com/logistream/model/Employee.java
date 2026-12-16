package com.logistream.model;
public abstract class Employee extends Person {
    private final String employeeCode;
    protected Employee(String code, String name, String phone) {
        super(name, phone); this.employeeCode = code;
    }
    public String getEmployeeCode() { return employeeCode; }
}
