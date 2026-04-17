package com.company.payroll.model;

/**
 * FullTimeEmployee class extending Employee.
 * Demonstrates inheritance and method overriding.
 * 
 * Salary Formula: Total = Basic + HRA + DA - PF
 */
public class FullTimeEmployee extends Employee {
    
    private static final long serialVersionUID = 1L;
    
    // Full-time specific attributes
    private double hra;   // House Rent Allowance (typically 40-50% of basic)
    private double da;    // Dearness Allowance (typically 10-20% of basic)
    private double pf;    // Provident Fund (typically 12% of basic)
    
    // Default percentages for calculations
    private static final double DEFAULT_HRA_PERCENT = 0.40;
    private static final double DEFAULT_DA_PERCENT = 0.15;
    private static final double DEFAULT_PF_PERCENT = 0.12;
    
    public FullTimeEmployee() {
        super();
        setEmployeeType("Full-Time");
    }
    
    public FullTimeEmployee(String empId, String name, double basicSalary) {
        super(empId, name, Math.max(0, basicSalary), "Full-Time");
        // Auto-calculate allowances based on basic salary
        calculateDefaultAllowances(Math.max(0, basicSalary));
    }
    
    public FullTimeEmployee(String empId, String name, double basicSalary,
                           double hra, double da, double pf) {
        super(empId, name, Math.max(0, basicSalary), "Full-Time");
        this.hra = Math.max(0, hra);
        this.da  = Math.max(0, da);
        this.pf  = Math.max(0, pf);
    }
    
    private void calculateDefaultAllowances(double basicSalary) {
        this.hra = basicSalary * DEFAULT_HRA_PERCENT;
        this.da = basicSalary * DEFAULT_DA_PERCENT;
        this.pf = basicSalary * DEFAULT_PF_PERCENT;
    }
    
    /**
     * Calculate salary for full-time employee.
     * Formula: Basic + HRA + DA - PF
     * Demonstrates method overriding (polymorphism)
     */
    @Override
    public double calculateSalary() {
        return getBasicSalary() + hra + da - pf;
    }
    
    /**
     * Get detailed salary breakdown for full-time employee.
     */
    @Override
    public SalaryBreakdown getSalaryBreakdown() {
        double grossSalary = getBasicSalary() + hra + da;
        double netSalary = grossSalary - pf;
        
        SalaryBreakdown breakdown = new SalaryBreakdown();
        breakdown.setBasicSalary(getBasicSalary());
        breakdown.setHra(hra);
        breakdown.setDa(da);
        breakdown.setPf(pf);
        breakdown.setOtherAllowances(0);
        breakdown.setOtherDeductions(0);
        breakdown.recalculate(); // Fix: recalculate after all fields are set
        
        return breakdown;
    }
    
    // Getters and Setters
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
    
    public void setBasicSalaryWithAutoAllowances(double basicSalary) {
        setBasicSalary(basicSalary);
        calculateDefaultAllowances(basicSalary);
    }
    
    @Override
    public String toString() {
        return String.format(
            "FullTimeEmployee[ID=%s, Name=%s, Basic=%.2f, HRA=%.2f, DA=%.2f, PF=%.2f, Net=%.2f]",
            getEmpId(), getName(), getBasicSalary(), hra, da, pf, calculateSalary()
        );
    }
}
