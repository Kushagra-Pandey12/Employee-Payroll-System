# Employee Payroll System

A comprehensive JavaFX-based Employee Management and Payroll System that demonstrates Object-Oriented Programming principles with a modern graphical user interface.

## Features

### Employee Management
- Add new employees (Full-Time and Part-Time)
- View complete employee list with dynamic TableView
- Search employees by name
- Filter employees by type
- Delete employees with confirmation
- Auto-generate employee IDs

### Payroll Processing
- Automatic salary calculation based on employee type
- Full-Time: Basic + HRA (40%) + DA (15%) - PF (12%)
- Part-Time: Hours Worked × Rate per Hour
- Generate detailed salary slips
- View payroll statistics

### Data Persistence
- In-memory storage using ArrayList
- File serialization for data persistence
- Automatic save/load on application start/exit

## System Architecture

### OOP Design Principles Demonstrated

1. **Encapsulation**: All classes use private fields with public getters/setters
2. **Inheritance**: `FullTimeEmployee` and `PartTimeEmployee` extend `Employee`
3. **Polymorphism**: `calculateSalary()` method is overridden in derived classes
4. **Abstraction**: `Employee` is an abstract class with abstract methods

### Class Hierarchy

```
Employee (Abstract)
├── FullTimeEmployee
│   ├── hra (House Rent Allowance)
│   ├── da (Dearness Allowance)
│   └── pf (Provident Fund)
│
└── PartTimeEmployee
    ├── hoursWorked
    └── ratePerHour
```

### Package Structure

```
com.company.payroll
├── model/          # Data models (Employee, FullTimeEmployee, PartTimeEmployee, SalaryBreakdown)
├── service/        # Business logic (EmployeeService)
├── view/           # JavaFX UI components
├── util/           # Utility classes (FormatterUtil)
└── MainApplication.java
```

## Prerequisites

- Java JDK 17 or higher
- Maven 3.6 or higher
- JavaFX 19 (managed by Maven)

## How to Run

### Method 1: Using Maven

```bash
# Navigate to project directory
cd employee-payroll-system

# Compile the project
mvn clean compile

# Run the application
mvn javafx:run
```

### Method 2: Using IDE (IntelliJ IDEA / Eclipse)

1. Open the project in your IDE
2. Wait for Maven to download dependencies
3. Navigate to `MainApplication.java`
4. Right-click and select "Run"

### Method 3: Build JAR and Run

```bash
# Build executable JAR
mvn clean package

# Run the JAR
java -jar target/employee-payroll-system-1.0.0.jar
```

## Screenshots

The application features a modern dark-themed UI with:
- **Dashboard**: Overview statistics and quick information
- **Add Employee Form**: Dynamic form with type-specific fields
- **Employee List**: Table view with search and filter capabilities
- **Payroll View**: Detailed salary slip generation

## Salary Calculation Logic

### Full-Time Employee
```
Gross Salary = Basic Salary + HRA + DA
             = Basic + (40% of Basic) + (15% of Basic)

Deductions = PF = 12% of Basic

Net Salary = Gross Salary - Deductions
           = Basic + HRA + DA - PF
```

### Part-Time Employee
```
Salary = Hours Worked × Rate per Hour
```

## Data Storage

Employee data is automatically saved to `employees.dat` file in the project root directory using Java serialization. The file is created automatically when you add your first employee.

## Keyboard Shortcuts

- Navigation is done through the sidebar menu
- All forms support Tab key for field navigation
- Enter key submits forms

## Error Handling

The application includes comprehensive error handling for:
- Invalid input validation
- Duplicate employee ID detection
- File I/O errors
- Empty field validation

## Future Enhancements

Potential improvements that can be added:
- Database integration (MySQL/PostgreSQL)
- Export salary slips to PDF
- Email salary slips
- Department management
- Leave tracking
- Tax calculation
- Report generation

## License

This project is created for educational purposes to demonstrate OOP concepts and JavaFX development.

## Author

Employee Payroll System - OOP Project
