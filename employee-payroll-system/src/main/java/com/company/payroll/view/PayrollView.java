package com.company.payroll.view;

import com.company.payroll.model.Employee;
import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.model.PartTimeEmployee;
import com.company.payroll.model.SalaryBreakdown;
import com.company.payroll.service.EmployeeService;
import com.company.payroll.util.FormatterUtil;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Note: GridPane import removed — layout now uses HBox/VBox throughout

/**
 * View for displaying salary slips and payroll information.
 * Shows detailed breakdown of salary components.
 */
public class PayrollView extends VBox {
    
    private ComboBox<String> employeeCombo;
    private VBox slipContainer;
    private EmployeeService employeeService;
    private Label statusLabel;
    
    public PayrollView() {
        this.employeeService = EmployeeService.getInstance();
        initializeUI();
        refreshEmployeeList();
    }
    
    private void initializeUI() {
        setSpacing(15);
        setPadding(new Insets(24, 30, 24, 30));
        setAlignment(Pos.TOP_CENTER);
        setStyle("-fx-background-color: #f0f2f5;");

        // Title
        Label titleLabel = new Label("Payroll & Salary Slip");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.web("#1a252f"));
        titleLabel.setAlignment(Pos.CENTER_LEFT);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        // Employee selection card
        VBox selectionCard = new VBox(12);
        selectionCard.setPadding(new Insets(18, 20, 18, 20));
        selectionCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        selectionCard.setMaxWidth(700);

        Label selectTitle = new Label("Select Employee");
        selectTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        selectTitle.setTextFill(Color.web("#2c3e50"));

        HBox selectionBox = new HBox(12);
        selectionBox.setAlignment(Pos.CENTER_LEFT);

        employeeCombo = new ComboBox<>();
        employeeCombo.setPrefWidth(320);
        employeeCombo.setStyle("-fx-font-size: 14px;");
        employeeCombo.setPromptText("Choose an employee...");

        Button generateButton = createStyledButton("Generate Slip", "#27ae60");
        Button refreshButton  = createStyledButton("Refresh List",  "#3498db");

        selectionBox.getChildren().addAll(employeeCombo, generateButton, refreshButton);
        selectionCard.getChildren().addAll(selectTitle, selectionBox);

        // Salary slip container
        slipContainer = new VBox(10);
        slipContainer.setPadding(new Insets(28));
        slipContainer.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);"
        );
        slipContainer.setMaxWidth(620);
        slipContainer.setAlignment(Pos.CENTER);
        slipContainer.setVisible(false);

        // Status label
        statusLabel = new Label();
        statusLabel.setFont(Font.font("Arial", 13));

        // Button actions
        generateButton.setOnAction(e -> generateSalarySlip());
        refreshButton .setOnAction(e -> refreshEmployeeList());

        getChildren().addAll(titleLabel, selectionCard, slipContainer, statusLabel);
    }
    
    private void refreshEmployeeList() {
        employeeCombo.getItems().clear();
        for (Employee emp : employeeService.getAllEmployees()) {
            employeeCombo.getItems().add(emp.getEmpId() + " - " + emp.getName());
        }
        statusLabel.setText("Employee list refreshed. Total: " + employeeService.getEmployeeCount());
        statusLabel.setTextFill(Color.web("#27ae60"));
    }
    
    private void generateSalarySlip() {
        String selected = employeeCombo.getValue();
        if (selected == null || selected.isEmpty()) {
            statusLabel.setText("Please select an employee!");
            statusLabel.setTextFill(Color.web("#e74c3c"));
            slipContainer.setVisible(false);
            return;
        }
        
        String empId = selected.split(" - ")[0];
        Employee employee = employeeService.findEmployeeById(empId);
        
        if (employee == null) {
            statusLabel.setText("Employee not found!");
            statusLabel.setTextFill(Color.web("#e74c3c"));
            return;
        }
        
        displaySalarySlip(employee);
        statusLabel.setText("Salary slip generated successfully!");
        statusLabel.setTextFill(Color.web("#27ae60"));
    }
    
    private void displaySalarySlip(Employee employee) {
        slipContainer.getChildren().clear();
        slipContainer.setVisible(true);

        SalaryBreakdown breakdown = employee.getSalaryBreakdown();
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        boolean isFT = employee instanceof FullTimeEmployee;

        // ── Coloured header band ──────────────────────────────────────────
        VBox headerBand = new VBox(4);
        headerBand.setAlignment(Pos.CENTER);
        headerBand.setPadding(new Insets(20, 24, 20, 24));
        headerBand.setStyle("-fx-background-color: linear-gradient(to right, #1a252f, #2c3e50); -fx-background-radius: 8 8 0 0;");

        Label companyLabel = new Label("⬡  PayrollPro");
        companyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        companyLabel.setTextFill(Color.WHITE);

        Label slipTitle = new Label("SALARY SLIP  —  " + currentDate.toUpperCase());
        slipTitle.setFont(Font.font("Arial", 12));
        slipTitle.setTextFill(Color.web("#95a5a6"));
        headerBand.getChildren().addAll(companyLabel, slipTitle);

        // ── Employee info strip ───────────────────────────────────────────
        HBox empStrip = new HBox(14);
        empStrip.setAlignment(Pos.CENTER_LEFT);
        empStrip.setPadding(new Insets(14, 20, 14, 20));
        empStrip.setStyle("-fx-background-color: #f8f9fa;");

        // Initials avatar
        String initials = getInitials(employee.getName());
        Label avatar = new Label(initials);
        avatar.setPrefSize(46, 46);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle(
            "-fx-background-color: " + (isFT ? "#d5e8d4" : "#e1d5e7") + ";" +
            "-fx-background-radius: 23; -fx-font-weight: bold; -fx-font-size: 15;"
        );
        avatar.setTextFill(Color.web(isFT ? "#1e8449" : "#7d3c98"));

        VBox empInfo = new VBox(3);
        Label empName = new Label(employee.getName());
        empName.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        empName.setTextFill(Color.web("#2c3e50"));

        Label empMeta = new Label(employee.getEmpId() + "   •   " + employee.getEmployeeType());
        empMeta.setFont(Font.font("Arial", 12));
        empMeta.setTextFill(Color.web("#7f8c8d"));
        empInfo.getChildren().addAll(empName, empMeta);

        empStrip.getChildren().addAll(avatar, empInfo);

        // ── Salary body ───────────────────────────────────────────────────
        VBox body = new VBox(10);
        body.setPadding(new Insets(18, 20, 18, 20));

        if (isFT) {
            FullTimeEmployee fte = (FullTimeEmployee) employee;

            // Earnings + Deductions side-by-side
            HBox twoCol = new HBox(16);

            VBox earningsBox = new VBox(8);
            earningsBox.setPadding(new Insets(12));
            earningsBox.setStyle("-fx-background-color: #f0faf3; -fx-background-radius: 8;");
            HBox.setHgrow(earningsBox, Priority.ALWAYS);
            Label earnHdr = sectionLabel("EARNINGS", "#1e8449");
            earningsBox.getChildren().addAll(
                earnHdr,
                slipRow("Basic Salary",        breakdown.getBasicSalary(), false),
                slipRow("HRA",                  breakdown.getHra(),         false),
                slipRow("Dearness Allowance",   breakdown.getDa(),          false),
                new Separator(),
                slipRow("Gross Salary",         breakdown.getGrossSalary(), true)
            );

            VBox deductBox = new VBox(8);
            deductBox.setPadding(new Insets(12));
            deductBox.setStyle("-fx-background-color: #fdf3f0; -fx-background-radius: 8;");
            HBox.setHgrow(deductBox, Priority.ALWAYS);
            Label deductHdr = sectionLabel("DEDUCTIONS", "#c0392b");
            deductBox.getChildren().addAll(
                deductHdr,
                slipRow("Provident Fund (PF)", fte.getPf(), false),
                new Separator(),
                slipRow("Total Deductions",    fte.getPf(), true)
            );

            twoCol.getChildren().addAll(earningsBox, deductBox);
            body.getChildren().add(twoCol);
        } else {
            PartTimeEmployee pte = (PartTimeEmployee) employee;
            VBox earnBox = new VBox(8);
            earnBox.setPadding(new Insets(12));
            earnBox.setStyle("-fx-background-color: #f0faf3; -fx-background-radius: 8;");
            earnBox.getChildren().addAll(
                sectionLabel("WORK DETAILS", "#1e8449"),
                slipRowStr("Hours Worked",   pte.getHoursWorked() + " hrs"),
                slipRowStr("Rate per Hour",  FormatterUtil.formatCurrency(pte.getRatePerHour()))
            );
            body.getChildren().add(earnBox);
        }

        // Net salary highlight
        HBox netRow = new HBox();
        netRow.setAlignment(Pos.CENTER_LEFT);
        netRow.setPadding(new Insets(14, 16, 14, 16));
        netRow.setStyle(
            "-fx-background-color: linear-gradient(to right, #1a5276, #2980b9);" +
            "-fx-background-radius: 8;"
        );
        Label netLbl = new Label("NET SALARY");
        netLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        netLbl.setTextFill(Color.WHITE);
        Region netSpacer = new Region();
        HBox.setHgrow(netSpacer, Priority.ALWAYS);
        Label netAmt = new Label(FormatterUtil.formatCurrency(breakdown.getNetSalary()));
        netAmt.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        netAmt.setTextFill(Color.WHITE);
        netRow.getChildren().addAll(netLbl, netSpacer, netAmt);
        body.getChildren().add(netRow);

        // Footer note
        Label footer = new Label("Computer-generated slip — no signature required.");
        footer.setFont(Font.font("Arial", 10));
        footer.setTextFill(Color.web("#aaa"));
        footer.setAlignment(Pos.CENTER);
        footer.setMaxWidth(Double.MAX_VALUE);

        slipContainer.getChildren().addAll(headerBand, empStrip, new Separator(), body, new Separator(), footer);
    }

    private Label sectionLabel(String text, String color) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        l.setTextFill(Color.web(color));
        return l;
    }

    private HBox slipRow(String label, double amount, boolean bold) {
        return slipRowStr(label, FormatterUtil.formatCurrency(amount), bold);
    }

    private HBox slipRowStr(String label, String value) {
        return slipRowStr(label, value, false);
    }

    private HBox slipRowStr(String label, String value, boolean bold) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.setFont(bold ? Font.font("Arial", FontWeight.BOLD, 13) : Font.font("Arial", 13));
        lbl.setTextFill(Color.web("#555"));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label val = new Label(value);
        val.setFont(bold ? Font.font("Arial", FontWeight.BOLD, 13) : Font.font("Arial", 13));
        val.setTextFill(Color.web(bold ? "#1e8449" : "#2c3e50"));
        row.getChildren().addAll(lbl, sp, val);
        return row;
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] p = name.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, 1).toUpperCase();
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
    }
    
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        String base  = "-fx-background-color:" + color + ";-fx-text-fill:white;" +
                       "-fx-font-size:13px;-fx-padding:9 22;-fx-background-radius:6;-fx-cursor:hand;";
        String hover = "-fx-background-color:derive(" + color + ",-12%);-fx-text-fill:white;" +
                       "-fx-font-size:13px;-fx-padding:9 22;-fx-background-radius:6;-fx-cursor:hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited (e -> button.setStyle(base));
        return button;
    }
}
