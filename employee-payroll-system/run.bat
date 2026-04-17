@echo off
REM Employee Payroll System - Run Script for Windows
REM This script compiles and runs the application using Maven

echo ==================================
echo Employee Payroll System
echo ==================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo Error: Maven is not installed. Please install Maven 3.6+
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo Error: Java is not installed. Please install JDK 17+
    exit /b 1
)

echo Java version:
java -version
echo.

echo Maven version:
mvn -version
echo.

REM Clean and compile
echo Compiling project...
mvn clean compile

if %errorlevel% neq 0 (
    echo Error: Compilation failed!
    exit /b 1
)

echo.
echo Starting Employee Payroll System...
echo.

REM Run the application
mvn javafx:run

pause
