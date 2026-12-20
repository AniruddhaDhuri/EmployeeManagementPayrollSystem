package com.corejava.employeepayroll.model;

import java.time.LocalDateTime;

public class Payroll {
    public enum Status { PENDING, PROCESSING, COMPLETED, FAILED }
    private final int payrollId;
    private final int employeeId;
    private final String employeeName;
    private final String payBasis;
    private final double grossSalary;
    private final double deductions;
    private final double netSalary;
    private Status status;
    private final LocalDateTime processingDate;

    public Payroll(int payrollId, Employee employee) {
        this.payrollId = payrollId;
        this.employeeId = employee.getEmployeeId();
        this.employeeName = employee.getName();
        this.payBasis = employee.getEmployeeType();
        this.grossSalary = employee.calculateSalary();
        this.deductions = 0;
        this.netSalary = grossSalary - deductions;
        this.status = Status.COMPLETED;
        this.processingDate = LocalDateTime.now();
    }
    public int getPayrollId() { return payrollId; }
    public int getEmployeeId() { return employeeId; }
    public double getNetSalary() { return netSalary; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    @Override public String toString() {
        return "Payroll{id=" + payrollId + ", employee=" + employeeName + " (" + employeeId
                + "), payBasis=" + payBasis + ", gross=" + grossSalary + ", deductions=" + deductions
                + ", net=" + netSalary + ", status=" + status + ", date=" + processingDate + "}";
    }
}
