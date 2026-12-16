package com.logistream.model;
import com.logistream.common.Validation;
public class Address {
    private final String line, city, postalCode;
    public Address(String line, String city, String postalCode) {
        this.line = Validation.required(line, "Address");
        this.city = Validation.required(city, "City");
        this.postalCode = postalCode == null ? "" : postalCode.trim();
    }
    public String getLine() { return line; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }
    @Override public String toString() { return line + ", " + city + " " + postalCode; }
}
