package com.company.payroll.service;

import com.company.payroll.model.Employee;
import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.model.PartTimeEmployee;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing employee data.
 * Handles CRUD operations and data persistence.
 * Uses ArrayList for in-memory storage and file serialization for persistence.
 */
public class EmployeeService {
    
    private static final String DATA_FILE = "employees.dat";
    private List<Employee> employees;
    private static EmployeeService instance;
    
    // Singleton pattern
    private EmployeeService() {
        this.employees = new ArrayList<>();
        loadFromFile();
    }
    
    public static synchronized EmployeeService getInstance() {
        if (instance == null) {
            instance = new EmployeeService();
        }
        return instance;
    }
    
    /**
     * Add a new employee to the system
     */
    public boolean addEmployee(Employee employee) {
        if (employee == null || employee.getEmpId() == null || employee.getEmpId().trim().isEmpty()) {
            return false;
        }
        
        // Check if employee ID already exists
        if (findEmployeeById(employee.getEmpId()) != null) {
            return false;
        }
        
        employees.add(employee);
        saveToFile();
        return true;
    }
    
    /**
     * Update existing employee
     */
    public boolean updateEmployee(Employee updatedEmployee) {
        if (updatedEmployee == null) return false;
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmpId().equals(updatedEmployee.getEmpId())) {
                employees.set(i, updatedEmployee);
                saveToFile();
                return true;
            }
        }
        return false;
    }
    
    /**
     * Delete employee by ID
     */
    public boolean deleteEmployee(String empId) {
        Employee employee = findEmployeeById(empId);
        if (employee != null) {
            employees.remove(employee);
            saveToFile();
            return true;
        }
        return false;
    }
    
    /**
     * Find employee by ID
     */
    public Employee findEmployeeById(String empId) {
        return employees.stream()
                .filter(e -> e.getEmpId().equals(empId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get all employees
     */
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }
    
    /**
     * Get employees by type
     */
    public List<Employee> getEmployeesByType(String type) {
        return employees.stream()
                .filter(e -> e.getEmployeeType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }
    
    /**
     * Get all full-time employees
     */
    public List<FullTimeEmployee> getFullTimeEmployees() {
        return employees.stream()
                .filter(e -> e instanceof FullTimeEmployee)
                .map(e -> (FullTimeEmployee) e)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all part-time employees
     */
    public List<PartTimeEmployee> getPartTimeEmployees() {
        return employees.stream()
                .filter(e -> e instanceof PartTimeEmployee)
                .map(e -> (PartTimeEmployee) e)
                .collect(Collectors.toList());
    }
    
    /**
     * Search employees by name
     */
    public List<Employee> searchEmployeesByName(String name) {
        String searchTerm = name.toLowerCase();
        return employees.stream()
                .filter(e -> e.getName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
    }
    
    /**
     * Get total employee count
     */
    public int getEmployeeCount() {
        return employees.size();
    }
    
    /**
     * Calculate total payroll for all employees
     */
    public double calculateTotalPayroll() {
        return employees.stream()
                .mapToDouble(Employee::calculateSalary)
                .sum();
    }
    
    /**
     * Load employees from file using deserialization
     */
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file))) {
            employees = (List<Employee>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading employees: " + e.getMessage());
            employees = new ArrayList<>();
        }
    }
    
    /**
     * Save employees to file using serialization
     */
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            oos.writeObject(employees);
        } catch (IOException e) {
            System.err.println("Error saving employees: " + e.getMessage());
        }
    }
    
    /**
     * Clear all employees (use with caution)
     */
    public void clearAll() {
        employees.clear();
        saveToFile();
    }
    
    /**
     * Generate next employee ID
     */
    public String generateNextEmployeeId() {
        int maxId = 0;
        for (Employee e : employees) {
            try {
                String idNum = e.getEmpId().replaceAll("[^0-9]", "");
                if (!idNum.isEmpty()) {
                    int num = Integer.parseInt(idNum);
                    if (num > maxId) maxId = num;
                }
            } catch (NumberFormatException ex) {
                // Ignore non-numeric IDs
            }
        }
        return String.format("EMP%03d", maxId + 1);
    }
}
