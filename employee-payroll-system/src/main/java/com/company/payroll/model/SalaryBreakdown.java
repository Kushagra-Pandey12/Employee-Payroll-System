package com.company.payroll.model;

import java.io.Serializable;

/**
 * Class to hold detailed salary breakdown information.
 * Used for displaying salary slips with all components.
 */
public class SalaryBreakdown implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private double basicSalary;
    private double hra;           // House Rent Allowance
    private double da;            // Dearness Allowance
    private double pf;            // Provident Fund
    private double otherAllowances;
    private double otherDeductions;
    private double grossSalary;
    private double totalDeductions;
    private double netSalary;
    
    // For part-time employees
    private int hoursWorked;
    private double ratePerHour;
    
    public SalaryBreakdown() {
    }
    
    // Constructor for full-time employees
    public SalaryBreakdown(double basicSalary, double hra, double da, double pf,
                          double otherAllowances, double otherDeductions) {
        this.basicSalary = basicSalary;
        this.hra = hra;
        this.da = da;
        this.pf = pf;
        this.otherAllowances = otherAllowances;
        this.otherDeductions = otherDeductions;
        calculateTotals();
    }
    
    // Constructor for part-time employees
    public SalaryBreakdown(int hoursWorked, double ratePerHour) {
        this.hoursWorked = hoursWorked;
        this.ratePerHour = ratePerHour;
        this.basicSalary = hoursWorked * ratePerHour;
        this.grossSalary = this.basicSalary;
        this.netSalary = this.basicSalary;
    }
    
    private void calculateTotals() {
        this.grossSalary = basicSalary + hra + da + otherAllowances;
        this.totalDeductions = pf + otherDeductions;
        this.netSalary = grossSalary - totalDeductions;
    }
    
    // Getters and Setters
    public double getBasicSalary() {
        return basicSalary;
    }
    
    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }
    
    public double getHra() {
        return hra;
    }
    
    public void setHra(double hra) {
        this.hra = hra;
    }
    
    public double getDa() {
        return da;
    }
    
    public void setDa(double da) {
        this.da = da;
    }
    
    public double getPf() {
        return pf;
    }
    
    public void setPf(double pf) {
        this.pf = pf;
    }
    
    public double getOtherAllowances() {
        return otherAllowances;
    }
    
    public void setOtherAllowances(double otherAllowances) {
        this.otherAllowances = otherAllowances;
    }
    
    public double getOtherDeductions() {
        return otherDeductions;
    }
    
    public void setOtherDeductions(double otherDeductions) {
        this.otherDeductions = otherDeductions;
    }
    
    /**
     * Recalculate all totals from current field values.
     * Call this after setting all components via setters.
     */
    public void recalculate() {
        calculateTotals();
    }
    
    public double getGrossSalary() {
        return grossSalary;
    }
    
    public double getTotalDeductions() {
        return totalDeductions;
    }
    
    public double getNetSalary() {
        return netSalary;
    }
    
    public int getHoursWorked() {
        return hoursWorked;
    }
    
    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = hoursWorked;
    }
    
    public double getRatePerHour() {
        return ratePerHour;
    }
    
    public void setRatePerHour(double ratePerHour) {
        this.ratePerHour = ratePerHour;
    }
    
    @Override
    public String toString() {
        return String.format(
            "SalaryBreakdown{basic=%.2f, hra=%.2f, da=%.2f, pf=%.2f, gross=%.2f, net=%.2f}",
            basicSalary, hra, da, pf, grossSalary, netSalary
        );
    }
}
