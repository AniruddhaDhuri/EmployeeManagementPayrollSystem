package com.corejava.employeepayroll.model;

import java.time.LocalDate;

public class ContractEmployee extends Employee {
    private final double hourlyRate, hoursWorked;

    public ContractEmployee(int id, String name, int age, String email, String phone,
                            String department, String designation, LocalDate joiningDate,
                            double hourlyRate, double hoursWorked) {
        super(id, name, age, email, phone, department, designation, joiningDate);
        this.hourlyRate = hourlyRate; this.hoursWorked = hoursWorked;
    }
    @Override public double calculateSalary() { return hourlyRate * hoursWorked; }
    @Override public String getEmployeeType() { return "CONTRACT"; }
}
