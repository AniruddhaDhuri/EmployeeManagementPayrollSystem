package com.corejava.employeepayroll.util;

import java.util.regex.Pattern;

public class InputValidator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public void validateEmployeeId(int id) {
        if (id <= 0) throw new IllegalArgumentException("Employee ID must be positive.");
    }
    public void validateName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
    }
    public void validateEmail(String email) {
        if (email == null || !EMAIL.matcher(email).matches())
            throw new IllegalArgumentException("Invalid email address.");
    }
    public void validateNonNegative(double value, String field) {
        if (value < 0) throw new IllegalArgumentException(field + " cannot be negative.");
    }
}
