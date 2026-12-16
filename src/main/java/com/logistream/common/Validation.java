package com.logistream.common;

public final class Validation {
    private Validation() {}
    public static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
    public static double positive(double value, String field) {
        if (value <= 0) throw new IllegalArgumentException(field + " must be greater than zero.");
        return value;
    }
    public static String email(String value) {
        required(value, "Email");
        if (!value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("Enter a valid email.");
        return value.trim().toLowerCase();
    }
}
