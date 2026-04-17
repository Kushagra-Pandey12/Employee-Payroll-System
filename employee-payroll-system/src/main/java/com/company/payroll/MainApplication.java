package com.company.payroll;

import com.company.payroll.service.EmployeeService;
import com.company.payroll.util.DataSeeder;
import com.company.payroll.view.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Main Application class for Employee Payroll System.
 * Entry point of the JavaFX application.
 */
public class MainApplication extends Application {
    
    private Stage primaryStage;
    private BorderPane rootLayout;
    private DashboardView dashboardView;
    private AddEmployeeView addEmployeeView;
    private EmployeeListView employeeListView;
    private PayrollView payrollView;
    private Label statusLabel;
    
    @Override
    public void start(Stage primaryStage) {
        // Seed sample data on first run
        DataSeeder.seedIfEmpty(EmployeeService.getInstance());

        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Employee Payroll System");
        this.primaryStage.setMinWidth(1000);
        this.primaryStage.setMinHeight(700);
        
        initializeRootLayout();
        initializeViews();
        showDashboard();
    }
    
    /**
     * Initialize the root layout with navigation sidebar
     */
    private void initializeRootLayout() {
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: #f0f2f5;");

        // Create header
        HBox header = createHeader();
        rootLayout.setTop(header);

        // Create sidebar navigation
        VBox sidebar = createSidebar();
        rootLayout.setLeft(sidebar);

        // Create status bar
        HBox statusBar = createStatusBar();
        rootLayout.setBottom(statusBar);

        Scene scene = new Scene(rootLayout, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Create the header bar
     */
    private HBox createHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(0, 25, 0, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(60);
        header.setStyle(
            "-fx-background-color: linear-gradient(to right, #1a252f, #2c3e50);" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);"
        );

        // Logo / icon placeholder
        Label iconLabel = new Label("⬡");
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        iconLabel.setTextFill(Color.web("#3498db"));

        Label titleLabel = new Label("  PayrollPro");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label versionLabel = new Label("v1.0  |  Employee Payroll System");
        versionLabel.setFont(Font.font("Arial", 12));
        versionLabel.setTextFill(Color.web("#7f8c8d"));

        header.getChildren().addAll(iconLabel, titleLabel, spacer, versionLabel);
        return header;
    }

    /**
     * Create the sidebar navigation menu
     */
    private VBox createSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 8, 20, 8));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        Label menuLabel = new Label("  NAVIGATION");
        menuLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        menuLabel.setTextFill(Color.web("#566573"));
        menuLabel.setPadding(new Insets(0, 0, 12, 6));

        // Navigation buttons  [icon, label, accent colour]
        Button dashboardBtn   = createNavButton("📊  Dashboard",     "#3498db");
        Button addEmployeeBtn = createNavButton("➕  Add Employee",  "#27ae60");
        Button employeeListBtn= createNavButton("👥  Employee List", "#9b59b6");
        Button payrollBtn     = createNavButton("💰  Payroll",       "#e74c3c");
        Button exitBtn        = createNavButton("🚪  Exit",          "#7f8c8d");

        dashboardBtn   .setOnAction(e -> { showDashboard();     updateStatus("Dashboard"); });
        addEmployeeBtn .setOnAction(e -> { showAddEmployee();   updateStatus("Add Employee"); });
        employeeListBtn.setOnAction(e -> { showEmployeeList();  updateStatus("Employee List"); });
        payrollBtn     .setOnAction(e -> { showPayroll();       updateStatus("Payroll"); });
        exitBtn        .setOnAction(e -> System.exit(0));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Thin divider above Exit
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #3d5166;");

        sidebar.getChildren().addAll(
            menuLabel,
            dashboardBtn, addEmployeeBtn, employeeListBtn, payrollBtn,
            spacer, sep, exitBtn
        );
        return sidebar;
    }

    /**
     * Create a navigation button
     */
    private Button createNavButton(String text, String accentColor) {
        Button button = new Button(text);
        button.setPrefWidth(194);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(11, 14, 11, 14));
        String base = "-fx-background-color: transparent; -fx-text-fill: #bdc3c7; " +
                      "-fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 6; " +
                      "-fx-border-color: transparent; -fx-border-width: 0 0 0 3;";
        String hover = "-fx-background-color: rgba(255,255,255,0.07); -fx-text-fill: white; " +
                       "-fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 6; " +
                       "-fx-border-color: " + accentColor + "; -fx-border-width: 0 0 0 3;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited (e -> button.setStyle(base));
        return button;
    }

    /**
     * Create the status bar
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setPadding(new Insets(6, 16, 6, 16));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-background-color: #1a252f;");

        Label dot = new Label("●");
        dot.setTextFill(Color.web("#27ae60"));
        dot.setFont(Font.font(10));

        statusLabel = new Label("Ready");
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setTextFill(Color.web("#95a5a6"));

        statusBar.getChildren().addAll(dot, statusLabel);
        return statusBar;
    }
    
    /**
     * Initialize all view components
     */
    private void initializeViews() {
        dashboardView = new DashboardView();
        addEmployeeView = new AddEmployeeView();
        employeeListView = new EmployeeListView();
        payrollView = new PayrollView();
    }
    
    /**
     * Show the dashboard view
     */
    private void showDashboard() {
        dashboardView.refreshStats();
        rootLayout.setCenter(dashboardView);
    }
    
    /**
     * Show the add employee view
     */
    private void showAddEmployee() {
        rootLayout.setCenter(addEmployeeView);
    }
    
    /**
     * Show the employee list view
     */
    private void showEmployeeList() {
        employeeListView.refreshData();
        rootLayout.setCenter(employeeListView);
    }
    
    /**
     * Show the payroll view
     */
    private void showPayroll() {
        rootLayout.setCenter(payrollView);
    }
    
    /**
     * Update status bar text
     */
    private void updateStatus(String section) {
        statusLabel.setText("Current Section: " + section);
    }
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        launch(args);
    }
}
