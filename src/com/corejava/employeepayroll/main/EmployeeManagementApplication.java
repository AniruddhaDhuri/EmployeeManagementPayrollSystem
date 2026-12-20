package com.corejava.employeepayroll.main;

import com.corejava.employeepayroll.exception.*;
import com.corejava.employeepayroll.manager.*;
import com.corejava.employeepayroll.model.*;
import com.corejava.employeepayroll.task.PayrollTask;
import com.corejava.employeepayroll.util.InputValidator;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

public class EmployeeManagementApplication {
    private final Scanner scanner = new Scanner(System.in);
    private final EmployeeManager employeeManager = new EmployeeManager();
    private final DepartmentManager departmentManager = new DepartmentManager(employeeManager);
    private final PayrollManager payrollManager = new PayrollManager(employeeManager);
    private final InputValidator validator = new InputValidator();

    public static void main(String[] args) {
        new EmployeeManagementApplication().run();
    }

    private void run() {
        System.out.println("=== Employee Management & Payroll Processing System ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> employeeMenu();
                    case 2 -> departmentMenu();
                    case 3 -> skillsMenu();
                    case 4 -> payrollMenu();
                    case 5 -> payrollQueueMenu();
                    case 6 -> reportsMenu();
                    case 7 -> bulkPayrollMenu();
                    case 8 -> concurrencyDemo();
                    case 9 -> payrollResultsMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid menu option.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        payrollManager.shutdown();
        scanner.close();
        System.out.println("Application closed. In-memory data has been cleared.");
    }

    private void printMenu() {
        System.out.println("\\n---------------- MAIN MENU ----------------");
        System.out.println("1. Employee Management");
        System.out.println("2. Department Management");
        System.out.println("3. Employee Skills Management");
        System.out.println("4. Salary Calculation / Payroll");
        System.out.println("5. Payroll Queue Management");
        System.out.println("6. Employee Reports");
        System.out.println("7. Bulk Payroll Processing (Multithreading)");
        System.out.println("8. Thread Safety Demonstration");
        System.out.println("9. Payroll Result Tracking");
        System.out.println("0. Exit");
    }

    private void employeeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\\n--- EMPLOYEE MANAGEMENT ---");
            System.out.println("1 Add  2 View all  3 Search ID  4 Search name");
            System.out.println("5 Update  6 Remove  7 Activate  8 Deactivate  0 Back");
            int c = readInt("Choice: ");
            switch (c) {
                case 1 -> addEmployee();
                case 2 -> employeeManager.getAllEmployees().forEach(Employee::displayEmployeeDetails);
                case 3 -> employeeManager.findById(readInt("Employee ID: ")).displayEmployeeDetails();
                case 4 -> employeeManager.searchByName(readLine("Name: "))
                        .forEach(Employee::displayEmployeeDetails);
                case 5 -> updateEmployee();
                case 6 -> employeeManager.removeEmployee(readInt("Employee ID: "));
                case 7 -> employeeManager.setActive(readInt("Employee ID: "), true);
                case 8 -> employeeManager.setActive(readInt("Employee ID: "), false);
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addEmployee() {
        int id = readInt("Employee ID: ");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String email = readLine("Email: ");
        String phone = readLine("Contact number: ");
        String department = readLine("Department: ");
        String designation = readLine("Designation: ");
        LocalDate joiningDate = readDate("Joining date (YYYY-MM-DD): ");
        String type = readLine("Employee type (PERMANENT/CONTRACT/INTERN): ").trim().toUpperCase();
        Employee employee;
        switch (type) {
            case "PERMANENT" -> employee = new PermanentEmployee(id, name, age, email, phone,
                    department, designation, joiningDate,
                    readDouble("Basic salary: "), readDouble("HRA: "), readDouble("DA: "),
                    readDouble("Other allowances: "), readDouble("Deductions: "));
            case "CONTRACT" -> employee = new ContractEmployee(id, name, age, email, phone,
                    department, designation, joiningDate,
                    readDouble("Hourly rate: "), readDouble("Hours worked: "));
            case "INTERN" -> employee = new Intern(id, name, age, email, phone,
                    department, designation, joiningDate,
                    readDouble("Monthly stipend: "), readDouble("Allowance: "));
            default -> throw new IllegalArgumentException("Employee type must be PERMANENT, CONTRACT, or INTERN.");
        }
        String skills = readLine("Skills (comma separated, blank if none): ");
        if (!skills.isBlank()) {
            for (String skill : skills.split(",")) employee.addSkill(skill.trim());
        }
        employeeManager.addEmployee(employee);
        departmentManager.addEmployeeToDepartment(employee);
    }

    private void updateEmployee() {
        int id = readInt("Employee ID to update: ");
        Employee e = employeeManager.findById(id);
        e.setName(readLine("New name [" + e.getName() + "]: "));
        e.setAge(readInt("New age: "));
        e.setEmail(readLine("New email: "));
        e.setContactNumber(readLine("New contact number: "));
        String oldDepartment = e.getDepartment();
        e.setDepartment(readLine("New department: "));
        e.setDesignation(readLine("New designation: "));
        e.setJoiningDate(readDate("New joining date (YYYY-MM-DD): "));
        departmentManager.moveEmployee(e, oldDepartment);
        System.out.println("Employee updated.");
    }

    private void departmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\\n--- DEPARTMENT MANAGEMENT ---");
            System.out.println("1 Add  2 View all  3 Search  4 Update  5 Remove  6 Members  0 Back");
            int c = readInt("Choice: ");
            switch (c) {
                case 1 -> {
                    int id = readInt("Department ID: ");
                    String name = readLine("Department name: ");
                    String head = readLine("Department head: ");
                    String location = readLine("Location: ");
                    departmentManager.addDepartment(new Department(id, name, head, location));
                }
                case 2 -> departmentManager.getAllDepartments().forEach(System.out::println);
                case 3 -> System.out.println(departmentManager.findDepartment(readInt("Department ID: ")));
                case 4 -> {
                    int id = readInt("Department ID: ");
                    departmentManager.updateDepartment(id, readLine("New name: "),
                            readLine("New head: "), readLine("New location: "));
                }
                case 5 -> departmentManager.removeDepartment(readInt("Department ID: "));
                case 6 -> departmentManager.displayMembers(readLine("Department name: "));
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void skillsMenu() {
        int id = readInt("Employee ID: ");
        Employee e = employeeManager.findById(id);
        System.out.println("Current skills: " + e.getSkills());
        System.out.println("1 Add skill  2 Remove skill  3 Search employees by skill");
        int c = readInt("Choice: ");
        if (c == 1) {
            e.addSkill(readLine("Skill: "));
            System.out.println("Skills: " + e.getSkills());
        } else if (c == 2) {
            e.removeSkill(readLine("Skill: "));
            System.out.println("Skills: " + e.getSkills());
        } else if (c == 3) {
            employeeManager.searchBySkill(readLine("Skill: ")).forEach(Employee::displayEmployeeDetails);
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void payrollMenu() {
        System.out.println("1 Calculate salary  2 Generate and process payroll  3 Payroll history");
        int c = readInt("Choice: ");
        if (c == 1) {
            Employee e = employeeManager.findById(readInt("Employee ID: "));
            System.out.printf("Estimated net salary: %.2f%n", e.calculateSalary());
        } else if (c == 2) {
            Employee e = employeeManager.findById(readInt("Employee ID: "));
            System.out.println(payrollManager.processOne(e));
        } else if (c == 3) {
            payrollManager.getHistory().forEach(System.out::println);
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void payrollQueueMenu() {
        System.out.println("1 Enqueue employee  2 View pending  3 Process next  4 Queue head  5 Remove completed");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> payrollManager.enqueue(employeeManager.findById(readInt("Employee ID: ")));
            case 2 -> payrollManager.displayQueue();
            case 3 -> System.out.println(payrollManager.processNext());
            case 4 -> System.out.println("Next: " + payrollManager.peekNext());
            case 5 -> System.out.println("Completed requests are removed when processed.");
            default -> System.out.println("Invalid option.");
        }
    }

    private void reportsMenu() {
        System.out.println("1 All  2 Department-wise  3 Designation-wise  4 Status-wise");
        System.out.println("5 Salary range  6 Count by department  7 Count by designation");
        System.out.println("8 Highest paid  9 Lowest paid  10 Insertion order  11 Sorted department names");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> employeeManager.getAllEmployees().forEach(Employee::displayEmployeeDetails);
            case 2 -> employeeManager.groupByDepartment().forEach((k,v) -> System.out.println(k + ": " + v));
            case 3 -> employeeManager.groupByDesignation().forEach((k,v) -> System.out.println(k + ": " + v));
            case 4 -> employeeManager.groupByStatus().forEach((k,v) -> System.out.println(k + ": " + v));
            case 5 -> {
                double min = readDouble("Minimum salary: ");
                double max = readDouble("Maximum salary: ");
                employeeManager.getAllEmployees().stream()
                        .filter(e -> e.calculateSalary() >= min && e.calculateSalary() <= max)
                        .forEach(Employee::displayEmployeeDetails);
            }
            case 6 -> System.out.println(employeeManager.countByDepartment());
            case 7 -> System.out.println(employeeManager.countByDesignation());
            case 8 -> employeeManager.highestPaid().ifPresent(Employee::displayEmployeeDetails);
            case 9 -> employeeManager.lowestPaid().ifPresent(Employee::displayEmployeeDetails);
            case 10 -> System.out.println(employeeManager.insertionOrderReport());
            case 11 -> System.out.println(employeeManager.sortedDepartmentReport());
            default -> System.out.println("Invalid option.");
        }
    }

    private void bulkPayrollMenu() {
        List<Employee> active = employeeManager.getActiveEmployees();
        if (active.isEmpty()) {
            System.out.println("No active employees available.");
            return;
        }
        List<Future<PayrollResult>> futures = new ArrayList<>();
        for (Employee e : active) futures.add(payrollManager.submit(new PayrollTask(e)));
        for (Future<PayrollResult> future : futures) {
            try {
                PayrollResult result = future.get();
                payrollManager.recordConcurrentResult(result);
                System.out.println(result);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                System.out.println("Bulk processing interrupted.");
                break;
            } catch (ExecutionException ex) {
                System.out.println("Payroll task failed: " + ex.getCause().getMessage());
            }
        }
        System.out.println("Bulk payroll completed. Results tracked: " + payrollManager.getConcurrentResults().size());
    }

    private void concurrencyDemo() {
        System.out.println("Demonstrating a shared counter with synchronized updates and AtomicInteger.");
        payrollManager.runThreadSafetyDemo();
    }

    private void payrollResultsMenu() {
        System.out.println("Concurrent payroll results:");
        payrollManager.getConcurrentResults().forEach((id, result) -> System.out.println(id + " -> " + result));
        System.out.println("Successful: " + payrollManager.successCount()
                + ", Failed: " + payrollManager.failureCount());
    }

    private int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid whole number."); }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt));
                validator.validateNonNegative(value, prompt);
                return value;
            } catch (NumberFormatException ex) { System.out.println("Enter a valid number."); }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try { return LocalDate.parse(readLine(prompt)); }
            catch (Exception ex) { System.out.println("Use date format YYYY-MM-DD."); }
        }
    }
}
