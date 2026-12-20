package com.corejava.employeepayroll.task;

import com.corejava.employeepayroll.model.Employee;
import com.corejava.employeepayroll.model.PayrollResult;

import java.util.concurrent.Callable;

public class PayrollTask implements Callable<PayrollResult> {
    private final Employee employee;
    public PayrollTask(Employee employee) { this.employee = employee; }

    @Override public PayrollResult call() {
        try {
            if (!employee.isActive()) throw new IllegalStateException("Employee is inactive.");
            double salary = employee.calculateSalary();
            if (salary < 0) throw new IllegalArgumentException("Calculated salary cannot be negative.");
            return new PayrollResult(employee.getEmployeeId(), employee.getName(),
                    salary, salary, true, "Processed by " + Thread.currentThread().getName());
        } catch (Exception ex) {
            return new PayrollResult(employee.getEmployeeId(), employee.getName(),
                    0, 0, false, ex.getMessage());
        }
    }
}
