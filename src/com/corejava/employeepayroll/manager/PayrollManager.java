package com.corejava.employeepayroll.manager;

import com.corejava.employeepayroll.exception.PayrollProcessingException;
import com.corejava.employeepayroll.model.*;
import com.corejava.employeepayroll.task.PayrollTask;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PayrollManager {
    private final EmployeeManager employeeManager;
    private final List<Payroll> history = new ArrayList<>();
    private final Map<Integer, Payroll> payrollByEmployee = new HashMap<>();
    private final Queue<Employee> pendingQueue = new ArrayDeque<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors()));
    private final ConcurrentMap<Integer, PayrollResult> concurrentResults = new ConcurrentHashMap<>();
    private final AtomicInteger payrollIdGenerator = new AtomicInteger(1000);
    private final AtomicInteger atomicCounter = new AtomicInteger();
    private int synchronizedCounter;
    private volatile boolean acceptingTasks = true;

    public PayrollManager(EmployeeManager employeeManager) { this.employeeManager = employeeManager; }

    public synchronized Payroll processOne(Employee employee) {
        if (!employee.isActive()) throw new PayrollProcessingException("Inactive employees cannot be paid.");
        Payroll payroll = new Payroll(payrollIdGenerator.incrementAndGet(), employee);
        history.add(payroll);
        payrollByEmployee.put(employee.getEmployeeId(), payroll);
        PayrollResult result = new PayrollResult(employee.getEmployeeId(), employee.getName(),
                employee.calculateSalary(), payroll.getNetSalary(), true, "Payroll processed");
        concurrentResults.put(employee.getEmployeeId(), result);
        return payroll;
    }
    public List<Payroll> getHistory() { return new ArrayList<>(history); }
    public void enqueue(Employee employee) {
        if (!employee.isActive()) throw new PayrollProcessingException("Cannot enqueue inactive employee.");
        pendingQueue.offer(employee);
        System.out.println("Payroll request queued.");
    }
    public Payroll processNext() {
        Employee next = pendingQueue.poll();
        if (next == null) throw new PayrollProcessingException("Payroll queue is empty.");
        return processOne(next);
    }
    public Employee peekNext() {
        Employee e = pendingQueue.peek();
        if (e == null) throw new PayrollProcessingException("Payroll queue is empty.");
        return e;
    }
    public void displayQueue() {
        if (pendingQueue.isEmpty()) System.out.println("No pending payroll requests.");
        else pendingQueue.forEach(e -> System.out.println(e.getEmployeeId() + " - " + e.getName()));
    }
    public Future<PayrollResult> submit(PayrollTask task) {
        if (!acceptingTasks) throw new IllegalStateException("Payroll executor is shutting down.");
        return executor.submit(task);
    }
    public void recordConcurrentResult(PayrollResult result) {
        concurrentResults.put(result.getEmployeeId(), result);
    }
    public ConcurrentMap<Integer, PayrollResult> getConcurrentResults() { return concurrentResults; }
    public long successCount() { return concurrentResults.values().stream().filter(PayrollResult::isSuccessful).count(); }
    public long failureCount() { return concurrentResults.values().stream().filter(r -> !r.isSuccessful()).count(); }

    public void runThreadSafetyDemo() {
        int workers = 4, increments = 10000;
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < workers; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < increments; j++) {
                    synchronized (this) { synchronizedCounter++; }
                    atomicCounter.incrementAndGet();
                }
            });
            threads.add(t); t.start();
        }
        for (Thread t : threads) {
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
        }
        System.out.println("Expected count: " + (workers * increments));
        System.out.println("Synchronized count: " + synchronizedCounter);
        System.out.println("AtomicInteger count: " + atomicCounter.get());
        System.out.println("volatile flag (visibility only): " + acceptingTasks);
    }
    public void shutdown() {
        acceptingTasks = false;
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
