package com.corejava.employeepayroll.manager;

import com.corejava.employeepayroll.exception.DepartmentNotFoundException;
import com.corejava.employeepayroll.model.Department;
import com.corejava.employeepayroll.model.Employee;

import java.util.*;

public class DepartmentManager {
    private final Map<Integer, Department> departments = new HashMap<>();
    private final Map<String, List<Employee>> employeesByDepartment = new HashMap<>();
    private final EmployeeManager employeeManager;

    public DepartmentManager(EmployeeManager employeeManager) { this.employeeManager = employeeManager; }

    public void addDepartment(Department department) {
        if (departments.containsKey(department.getDepartmentId()))
            throw new IllegalArgumentException("Department ID already exists.");
        departments.put(department.getDepartmentId(), department);
        employeesByDepartment.putIfAbsent(department.getName(), new ArrayList<>());
        System.out.println("Department added.");
    }
    public Department findDepartment(int id) {
        Department d = departments.get(id);
        if (d == null) throw new DepartmentNotFoundException("Department not found: " + id);
        return d;
    }
    public Collection<Department> getAllDepartments() { return new ArrayList<>(departments.values()); }
    public void updateDepartment(int id, String name, String head, String location) {
        Department d = findDepartment(id);
        String old = d.getName();
        List<Employee> members = employeesByDepartment.remove(old);
        d.setName(name); d.setDepartmentHead(head); d.setLocation(location);
        employeesByDepartment.put(name, members == null ? new ArrayList<>() : members);
        if (members != null) members.forEach(e -> e.setDepartment(name));
    }
    public void removeDepartment(int id) {
        Department d = findDepartment(id);
        if (!d.getEmployees().isEmpty())
            throw new IllegalStateException("Move employees out of this department before removing it.");
        departments.remove(id);
        employeesByDepartment.remove(d.getName());
        System.out.println("Department removed.");
    }
    public void addEmployeeToDepartment(Employee employee) {
        employeesByDepartment.computeIfAbsent(employee.getDepartment(), k -> new ArrayList<>()).add(employee);
        departments.values().stream().filter(d -> d.getName().equalsIgnoreCase(employee.getDepartment()))
                .findFirst().ifPresent(d -> { if (!d.getEmployees().contains(employee)) d.getEmployees().add(employee); });
    }
    public void moveEmployee(Employee employee, String oldDepartment) {
        List<Employee> oldList = employeesByDepartment.get(oldDepartment);
        if (oldList != null) oldList.remove(employee);
        departments.values().stream().filter(d -> d.getName().equalsIgnoreCase(oldDepartment))
                .findFirst().ifPresent(d -> d.getEmployees().remove(employee));
        addEmployeeToDepartment(employee);
    }
    public void displayMembers(String departmentName) {
        List<Employee> members = employeesByDepartment.getOrDefault(departmentName, Collections.emptyList());
        if (members.isEmpty()) System.out.println("No employees found in " + departmentName);
        else members.forEach(Employee::displayEmployeeDetails);
    }
}
