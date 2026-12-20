package com.corejava.employeepayroll.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public abstract class Employee {
    private final int employeeId;
    private String name;
    private int age;
    private String email;
    private String contactNumber;
    private String department;
    private String designation;
    private LocalDate joiningDate;
    private final Set<String> skills = new HashSet<>();
    private boolean active = true;

    protected Employee(int employeeId, String name, int age, String email, String contactNumber,
                       String department, String designation, LocalDate joiningDate) {
        this.employeeId = employeeId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.contactNumber = contactNumber;
        this.department = department;
        this.designation = designation;
        this.joiningDate = joiningDate;
    }

    public abstract double calculateSalary();
    public abstract String getEmployeeType();

    public void addSkill(String skill) {
        if (skill == null || skill.isBlank()) throw new IllegalArgumentException("Skill cannot be empty.");
        skills.add(skill.trim());
    }
    public void removeSkill(String skill) { skills.remove(skill); }
    public void displayEmployeeDetails() { System.out.println(this); }

    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getEmail() { return email; }
    public String getContactNumber() { return contactNumber; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public Set<String> getSkills() { return skills; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setEmail(String email) { this.email = email; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setDepartment(String department) { this.department = department; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "\\nEmployee ID: " + employeeId + "\\nName: " + name + "\\nAge: " + age
                + "\\nEmail: " + email + "\\nContact: " + contactNumber
                + "\\nDepartment: " + department + "\\nDesignation: " + designation
                + "\\nJoining date: " + joiningDate + "\\nType: " + getEmployeeType()
                + "\\nSkills: " + skills + "\\nStatus: " + (active ? "ACTIVE" : "INACTIVE")
                + "\\nCalculated salary: " + String.format("%.2f", calculateSalary());
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Employee other)) return false;
        return employeeId == other.employeeId;
    }
    @Override public int hashCode() { return Objects.hash(employeeId); }
}
