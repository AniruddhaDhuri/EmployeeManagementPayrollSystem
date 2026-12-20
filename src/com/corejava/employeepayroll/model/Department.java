package com.corejava.employeepayroll.model;

import java.util.ArrayList;
import java.util.List;

public class Department {
    private final int departmentId;
    private String name, departmentHead, location;
    private final List<Employee> employees = new ArrayList<>();

    public Department(int departmentId, String name, String departmentHead, String location) {
        this.departmentId = departmentId; this.name = name;
        this.departmentHead = departmentHead; this.location = location;
    }
    public int getDepartmentId() { return departmentId; }
    public String getName() { return name; }
    public String getDepartmentHead() { return departmentHead; }
    public String getLocation() { return location; }
    public List<Employee> getEmployees() { return employees; }
    public void setName(String name) { this.name = name; }
    public void setDepartmentHead(String departmentHead) { this.departmentHead = departmentHead; }
    public void setLocation(String location) { this.location = location; }
    @Override public String toString() {
        return "Department{id=" + departmentId + ", name='" + name + "', head='" + departmentHead
                + "', location='" + location + "', employees=" + employees.size() + "}";
    }
}
