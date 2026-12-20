package com.corejava.employeepayroll.model;

import java.time.LocalDate;

public class Intern extends Employee {
    private final double stipend, allowance;

    public Intern(int id, String name, int age, String email, String phone,
                  String department, String designation, LocalDate joiningDate,
                  double stipend, double allowance) {
        super(id, name, age, email, phone, department, designation, joiningDate);
        this.stipend = stipend; this.allowance = allowance;
    }
    @Override public double calculateSalary() { return stipend + allowance; }
    @Override public String getEmployeeType() { return "INTERN"; }
}
