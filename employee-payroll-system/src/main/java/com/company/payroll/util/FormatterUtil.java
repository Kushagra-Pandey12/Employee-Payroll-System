package com.company.payroll.util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class for formatting values in the application.
 */
public class FormatterUtil {
    
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0.00%");
    
    /**
     * Format a double as currency string
     */
    public static String formatCurrency(double amount) {
        return "₹" + CURRENCY_FORMAT.format(amount);
    }
    
    /**
     * Format a double as currency with symbol
     */
    public static String formatCurrency(double amount, String symbol) {
        return symbol + CURRENCY_FORMAT.format(amount);
    }
    
    /**
     * Format a number with commas
     */
    public static String formatNumber(double number) {
        return CURRENCY_FORMAT.format(number);
    }
    
    /**
     * Format as percentage
     */
    public static String formatPercent(double decimal) {
        return PERCENT_FORMAT.format(decimal);
    }
    
    /**
     * Parse a currency string to double
     */
    public static double parseCurrency(String currencyStr) {
        if (currencyStr == null || currencyStr.trim().isEmpty()) {
            return 0.0;
        }
        try {
            // Remove currency symbols and commas
            String clean = currencyStr.replaceAll("[₹$,]", "").trim();
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    /**
     * Validate employee ID format
     */
    public static boolean isValidEmployeeId(String empId) {
        return empId != null && !empId.trim().isEmpty() && empId.matches("^[A-Za-z0-9_-]+$");
    }
    
    /**
     * Validate name (letters and spaces only)
     */
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.matches("^[A-Za-z\\s]+$");
    }
    
    /**
     * Validate positive number
     */
    public static boolean isPositiveNumber(double number) {
        return number > 0;
    }
    
    /**
     * Validate non-negative number
     */
    public static boolean isNonNegative(double number) {
        return number >= 0;
    }
    
    /**
     * Capitalize first letter of each word
     */
    public static String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        String[] words = input.toLowerCase().split("\\s+");
        StringBuilder result = new StringBuilder();
        
        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1))
                      .append(" ");
            }
        }
        
        return result.toString().trim();
    }
}
