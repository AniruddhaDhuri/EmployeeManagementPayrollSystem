# Employee Management & Payroll Processing System

A console-based Core Java project implementing the supplied PRD using Java 17+.
No database, persistence, Spring, or third-party libraries are used. All data is
kept in memory and is lost when the application exits.

## Run

From the project root:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.corejava.employeepayroll.main.EmployeeManagementApplication
```

On Windows PowerShell:

```powershell
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac -d out @sources.txt
java -cp out com.corejava.employeepayroll.main.EmployeeManagementApplication
```

## Package structure

- `main`: console menu and application entry point
- `model`: Employee hierarchy, Department, Payroll, PayrollResult
- `manager`: employee, department, payroll business operations
- `task`: Callable payroll task
- `exception`: custom business exceptions
- `util`: reusable input validation

## Modules

1. Employee management: ArrayList + HashMap
2. Department management: HashMap + department employee grouping
3. Skills management: HashSet
4. Employee types and salary calculation: abstract Employee + polymorphic subclasses
5. Payroll management and in-session history
6. Payroll queue: ArrayDeque (FIFO)
7. Reports: HashMap, LinkedHashMap, TreeMap
8. Bulk payroll: ExecutorService, thread pool, Callable, Future
9. Shared-data safety: synchronization, AtomicInteger, volatile demonstration
10. Concurrent payroll result tracking: ConcurrentHashMap
11. Validation and custom exceptions

The implementation is intentionally kept as a single integrated console application.
