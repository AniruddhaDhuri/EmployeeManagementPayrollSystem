package com.corejava.employeepayroll.model;

import java.time.LocalDate;

public class PermanentEmployee extends Employee {
    private final double basicSalary, hra, da, allowances, deductions;

    public PermanentEmployee(int id, String name, int age, String email, String phone,
                             String department, String designation, LocalDate joiningDate,
                             double basicSalary, double hra, double da, double allowances, double deductions) {
        super(id, name, age, email, phone, department, designation, joiningDate);
        this.basicSalary = basicSalary; this.hra = hra; this.da = da;
        this.allowances = allowances; this.deductions = deductions;
    }
    @Override public double calculateSalary() {
        return basicSalary + hra + da + allowances - deductions;
    }
    @Override public String getEmployeeType() { return "PERMANENT"; }
}
