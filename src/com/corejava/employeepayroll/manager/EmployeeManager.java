package com.corejava.employeepayroll.manager;

import com.corejava.employeepayroll.exception.DuplicateEmployeeException;
import com.corejava.employeepayroll.exception.EmployeeNotFoundException;
import com.corejava.employeepayroll.model.Employee;

import java.util.*;
import java.util.stream.Collectors;

public class EmployeeManager {
    private final List<Employee> employeeList = new ArrayList<>();
    private final Map<Integer, Employee> employeeMap = new HashMap<>();

    public void addEmployee(Employee employee) {
        if (employeeMap.containsKey(employee.getEmployeeId()))
            throw new DuplicateEmployeeException("Employee ID already exists: " + employee.getEmployeeId());
        employeeList.add(employee);
        employeeMap.put(employee.getEmployeeId(), employee);
        System.out.println("Employee registered.");
    }
    public Employee findById(int id) {
        Employee e = employeeMap.get(id);
        if (e == null) throw new EmployeeNotFoundException("Employee not found: " + id);
        return e;
    }
    public List<Employee> searchByName(String name) {
        return employeeList.stream().filter(e -> e.getName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }
    public List<Employee> searchBySkill(String skill) {
        return employeeList.stream().filter(e -> e.getSkills().stream()
                .anyMatch(s -> s.equalsIgnoreCase(skill))).collect(Collectors.toList());
    }
    public void updateEmployee(int id, String name, int age, String email, String phone,
                               String department, String designation, java.time.LocalDate joiningDate) {
        Employee e = findById(id);
        e.setName(name); e.setAge(age); e.setEmail(email); e.setContactNumber(phone);
        e.setDepartment(department); e.setDesignation(designation); e.setJoiningDate(joiningDate);
    }
    public void removeEmployee(int id) {
        Employee e = findById(id);
        employeeList.remove(e);
        employeeMap.remove(id);
        System.out.println("Employee removed.");
    }
    public void setActive(int id, boolean active) {
        findById(id).setActive(active);
        System.out.println("Employee status changed to " + (active ? "ACTIVE" : "INACTIVE"));
    }
    public List<Employee> getAllEmployees() { return new ArrayList<>(employeeList); }
    public List<Employee> getActiveEmployees() {
        return employeeList.stream().filter(Employee::isActive).collect(Collectors.toList());
    }
    public Map<String, List<Employee>> groupByDepartment() {
        return employeeList.stream().collect(Collectors.groupingBy(Employee::getDepartment));
    }
    public Map<String, List<Employee>> groupByDesignation() {
        return employeeList.stream().collect(Collectors.groupingBy(Employee::getDesignation));
    }
    public Map<String, List<Employee>> groupByStatus() {
        return employeeList.stream().collect(Collectors.groupingBy(e -> e.isActive() ? "ACTIVE" : "INACTIVE"));
    }
    public Map<String, Long> countByDepartment() {
        return employeeList.stream().collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
    }
    public Map<String, Long> countByDesignation() {
        return employeeList.stream().collect(Collectors.groupingBy(Employee::getDesignation, Collectors.counting()));
    }
    public Optional<Employee> highestPaid() {
        return employeeList.stream().max(Comparator.comparingDouble(Employee::calculateSalary));
    }
    public Optional<Employee> lowestPaid() {
        return employeeList.stream().min(Comparator.comparingDouble(Employee::calculateSalary));
    }
    public Map<Integer, String> insertionOrderReport() {
        Map<Integer, String> report = new LinkedHashMap<>();
        for (Employee e : employeeList) report.put(e.getEmployeeId(), e.getName());
        return report;
    }
    public Map<String, Long> sortedDepartmentReport() {
        Map<String, Long> sorted = new TreeMap<>();
        sorted.putAll(countByDepartment());
        return sorted;
    }
}
