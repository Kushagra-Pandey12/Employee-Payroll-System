#!/bin/bash

# Employee Payroll System - Run Script
# This script compiles and runs the application using Maven

echo "=================================="
echo "Employee Payroll System"
echo "=================================="
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed. Please install Maven 3.6+"
    exit 1
fi

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed. Please install JDK 17+"
    exit 1
fi

echo "Java version:"
java -version
echo ""

echo "Maven version:"
mvn -version
echo ""

# Clean and compile
echo "Compiling project..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "Error: Compilation failed!"
    exit 1
fi

echo ""
echo "Starting Employee Payroll System..."
echo ""

# Run the application
mvn javafx:run
