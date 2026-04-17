package com.company.payroll.util;

import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.model.PartTimeEmployee;
import com.company.payroll.service.EmployeeService;

/**
 * Seeds the application with realistic sample data on the very first run.
 * Skipped if employees already exist (idempotent).
 */
public class DataSeeder {

    public static void seedIfEmpty(EmployeeService service) {
        if (service.getEmployeeCount() > 0) {
            return; // Already has data — don't overwrite
        }

        // ── Full-Time Employees ───────────────────────────────────────────
        service.addEmployee(new FullTimeEmployee("EMP001", "Arjun Sharma",    75000));
        service.addEmployee(new FullTimeEmployee("EMP002", "Priya Nair",      68000));
        service.addEmployee(new FullTimeEmployee("EMP003", "Rahul Mehta",     92000));
        service.addEmployee(new FullTimeEmployee("EMP004", "Sneha Patel",     55000));
        service.addEmployee(new FullTimeEmployee("EMP005", "Vikram Singh",   110000));
        service.addEmployee(new FullTimeEmployee("EMP006", "Ananya Reddy",    83000));
        service.addEmployee(new FullTimeEmployee("EMP007", "Kiran Kumar",     47000));
        service.addEmployee(new FullTimeEmployee("EMP008", "Deepa Krishnan",  61000));

        // ── Part-Time Employees ──────────────────────────────────────────
        // EMP ID, Name, hoursWorked, ratePerHour
        service.addEmployee(new PartTimeEmployee("EMP009", "Aakash Joshi",    120, 350));
        service.addEmployee(new PartTimeEmployee("EMP010", "Meera Iyer",       80, 500));
        service.addEmployee(new PartTimeEmployee("EMP011", "Suresh Babu",     160, 275));
        service.addEmployee(new PartTimeEmployee("EMP012", "Lakshmi Pillai",   60, 600));
    }
}
