package com.company.payroll.model;

import java.io.Serializable;

/**
 * Abstract base class for all employee types.
 * Demonstrates abstraction and encapsulation principles of OOP.
 */
public abstract class Employee implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String empId;
    private String name;
    private double basicSalary;
    private String employeeType;
    
    public Employee() {
    }
    
    public Employee(String empId, String name, double basicSalary, String employeeType) {
        this.empId = empId;
        this.name = name;
        this.basicSalary = basicSalary;
        this.employeeType = employeeType;
    }
    
    // Abstract method to be implemented by subclasses - demonstrates polymorphism
    public abstract double calculateSalary();
    
    // Abstract method to get detailed salary breakdown
    public abstract SalaryBreakdown getSalaryBreakdown();
    
    // Getters and Setters - demonstrates encapsulation
    public String getEmpId() {
        return empId;
    }
    
    public void setEmpId(String empId) {
        this.empId = empId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public double getBasicSalary() {
        return basicSalary;
    }
    
    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }
    
    public String getEmployeeType() {
        return employeeType;
    }
    
    public void setEmployeeType(String employeeType) {
        this.employeeType = employeeType;
    }
    
    @Override
    public String toString() {
        return "Employee [ID=" + empId + ", Name=" + name + ", Type=" + employeeType + "]";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return empId.equals(employee.empId);
    }
    
    @Override
    public int hashCode() {
        return empId.hashCode();
    }
}
