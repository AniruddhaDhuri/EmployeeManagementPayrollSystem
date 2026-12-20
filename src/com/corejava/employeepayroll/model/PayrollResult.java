package com.corejava.employeepayroll.model;

import java.time.LocalDateTime;

public class PayrollResult {
    private final int employeeId;
    private final String employeeName;
    private final double grossSalary;
    private final double netSalary;
    private final boolean successful;
    private final String message;
    private final LocalDateTime processedAt;

    public PayrollResult(int employeeId, String employeeName, double grossSalary,
                         double netSalary, boolean successful, String message) {
        this.employeeId = employeeId; this.employeeName = employeeName;
        this.grossSalary = grossSalary; this.netSalary = netSalary;
        this.successful = successful; this.message = message;
        this.processedAt = LocalDateTime.now();
    }
    public int getEmployeeId() { return employeeId; }
    public boolean isSuccessful() { return successful; }
    @Override public String toString() {
        return "PayrollResult{employeeId=" + employeeId + ", name='" + employeeName
                + "', gross=" + grossSalary + ", net=" + netSalary + ", status="
                + (successful ? "COMPLETED" : "FAILED") + ", message='" + message
                + "', processedAt=" + processedAt + "}";
    }
}
