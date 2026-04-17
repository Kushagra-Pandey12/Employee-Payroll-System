module com.company.payroll {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    
    opens com.company.payroll.model to java.base;
    
    exports com.company.payroll;
}
