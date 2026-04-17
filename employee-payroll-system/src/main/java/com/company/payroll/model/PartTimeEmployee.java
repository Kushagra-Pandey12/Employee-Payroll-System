package com.company.payroll.model;

/**
 * PartTimeEmployee class extending Employee.
 * Demonstrates inheritance and method overriding.
 * 
 * Salary Formula: Salary = hoursWorked × ratePerHour
 */
public class PartTimeEmployee extends Employee {
    
    private static final long serialVersionUID = 1L;
    
    // Part-time specific attributes
    private int hoursWorked;
    private double ratePerHour;
    
    public PartTimeEmployee() {
        super();
        setEmployeeType("Part-Time");
    }
    
    public PartTimeEmployee(String empId, String name, int hoursWorked, double ratePerHour) {
        super(empId, name, 0, "Part-Time");
        this.hoursWorked = Math.max(0, hoursWorked);
        this.ratePerHour = Math.max(0, ratePerHour);
        // Basic salary is calculated from hours and rate
        setBasicSalary(calculateSalary());
    }
    
    /**
     * Calculate salary for part-time employee.
     * Formula: hoursWorked × ratePerHour
     * Demonstrates method overriding (polymorphism)
     */
    @Override
    public double calculateSalary() {
        return hoursWorked * ratePerHour;
    }
    
    /**
     * Get detailed salary breakdown for part-time employee.
     */
    @Override
    public SalaryBreakdown getSalaryBreakdown() {
        return new SalaryBreakdown(hoursWorked, ratePerHour);
    }
    
    // Getters and Setters
    public int getHoursWorked() {
        return hoursWorked;
    }
    
    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = hoursWorked;
        setBasicSalary(calculateSalary());
    }
    
    public double getRatePerHour() {
        return ratePerHour;
    }
    
    public void setRatePerHour(double ratePerHour) {
        this.ratePerHour = ratePerHour;
        setBasicSalary(calculateSalary());
    }
    
    /**
     * Update both hours and rate together
     */
    public void setWorkDetails(int hoursWorked, double ratePerHour) {
        this.hoursWorked = hoursWorked;
        this.ratePerHour = ratePerHour;
        setBasicSalary(calculateSalary());
    }
    
    @Override
    public String toString() {
        return String.format(
            "PartTimeEmployee[ID=%s, Name=%s, Hours=%d, Rate=%.2f, Total=%.2f]",
            getEmpId(), getName(), hoursWorked, ratePerHour, calculateSalary()
        );
    }
}
