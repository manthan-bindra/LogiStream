package com.logistream.common;
public final class PasswordPolicy {
    private PasswordPolicy(){}
    public static void validate(String password){
        if(password==null||password.length()<6)throw new IllegalArgumentException("Password must contain at least 6 characters.");
    }
}
