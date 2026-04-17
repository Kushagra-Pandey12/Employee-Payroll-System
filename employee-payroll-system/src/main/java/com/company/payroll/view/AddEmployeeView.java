package com.company.payroll.view;

import com.company.payroll.model.Employee;
import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.model.PartTimeEmployee;
import com.company.payroll.service.EmployeeService;
import com.company.payroll.util.FormatterUtil;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * View for adding new employees to the system.
 * Contains dynamic form fields based on employee type selection, plus live salary preview.
 */
public class AddEmployeeView extends VBox {

    private TextField empIdField;
    private TextField nameField;
    private ComboBox<String> employeeTypeCombo;

    // Full-time fields
    private TextField basicSalaryField;
    private TextField hraField;
    private TextField daField;
    private TextField pfField;
    private CheckBox autoCalculateCheck;

    // Part-time fields
    private TextField hoursWorkedField;
    private TextField ratePerHourField;

    // Dynamic area + feedback
    private VBox dynamicFieldsContainer;
    private Label resultLabel;

    // Live preview labels
    private Label previewGross;
    private Label previewDeductions;
    private Label previewNet;
    private VBox previewCard;

    private EmployeeService employeeService;

    public AddEmployeeView() {
        this.employeeService = EmployeeService.getInstance();
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(16);
        setPadding(new Insets(24, 30, 24, 30));
        setAlignment(Pos.TOP_LEFT);
        setStyle("-fx-background-color: #f0f2f5;");

        // ── Page title ───────────────────────────────────────────────────
        Label titleLabel = new Label("Add New Employee");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.web("#1a252f"));

        // ── Two-column layout: form | preview ────────────────────────────
        HBox columns = new HBox(20);
        columns.setAlignment(Pos.TOP_LEFT);

        // ── Form card ────────────────────────────────────────────────────
        VBox formCard = new VBox(14);
        formCard.setPadding(new Insets(22));
        formCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        formCard.setPrefWidth(480);

        Label formTitle = new Label("Employee Information");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        formTitle.setTextFill(Color.web("#2c3e50"));

        empIdField = field("Employee ID");
        empIdField.setText(employeeService.generateNextEmployeeId());

        nameField = field("Full Name");

        employeeTypeCombo = new ComboBox<>();
        employeeTypeCombo.getItems().addAll("Full-Time", "Part-Time");
        employeeTypeCombo.setValue("Full-Time");
        employeeTypeCombo.setPrefWidth(280);
        employeeTypeCombo.setStyle("-fx-font-size: 13px; -fx-background-radius: 6;");

        dynamicFieldsContainer = new VBox(10);

        resultLabel = new Label();
        resultLabel.setWrapText(true);
        resultLabel.setFont(Font.font("Arial", 13));

        // Buttons
        HBox btnRow = new HBox(10);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        Button addBtn      = btn("✔  Add Employee", "#27ae60");
        Button clearBtn    = btn("✖  Clear",         "#7f8c8d");
        Button genIdBtn    = btn("⟳  New ID",        "#3498db");
        addBtn  .setOnAction(e -> addEmployee());
        clearBtn.setOnAction(e -> clearForm());
        genIdBtn.setOnAction(e -> empIdField.setText(employeeService.generateNextEmployeeId()));
        btnRow.getChildren().addAll(addBtn, clearBtn, genIdBtn);

        formCard.getChildren().addAll(
            formTitle,
            row("Employee ID",   empIdField),
            row("Full Name",     nameField),
            row("Employee Type", employeeTypeCombo),
            new Separator(),
            dynamicFieldsContainer,
            new Separator(),
            btnRow,
            resultLabel
        );

        // ── Preview card ─────────────────────────────────────────────────
        previewCard = new VBox(12);
        previewCard.setPadding(new Insets(22));
        previewCard.setPrefWidth(260);
        previewCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );

        Label previewTitle = new Label("Live Salary Preview");
        previewTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        previewTitle.setTextFill(Color.web("#2c3e50"));

        previewGross      = new Label("—");
        previewDeductions = new Label("—");
        previewNet        = new Label("—");

        previewCard.getChildren().addAll(
            previewTitle,
            previewRow("Gross Salary",    previewGross,      "#27ae60"),
            previewRow("Total Deductions",previewDeductions, "#e74c3c"),
            new Separator(),
            previewRow("Net Salary",      previewNet,        "#2980b9")
        );

        columns.getChildren().addAll(formCard, previewCard);

        getChildren().addAll(titleLabel, columns);

        // Wire up type selector
        employeeTypeCombo.setOnAction(e -> { updateDynamicFields(); refreshPreview(); });
        updateDynamicFields();
    }

    // ── Dynamic fields ────────────────────────────────────────────────────

    private void updateDynamicFields() {
        dynamicFieldsContainer.getChildren().clear();
        if ("Full-Time".equals(employeeTypeCombo.getValue())) setupFullTimeFields();
        else                                                   setupPartTimeFields();
    }

    private void setupFullTimeFields() {
        basicSalaryField = field("Basic Salary (₹)");
        autoCalculateCheck = new CheckBox("Auto-calculate HRA / DA / PF");
        autoCalculateCheck.setSelected(true);
        autoCalculateCheck.setStyle("-fx-font-size: 13px;");

        hraField = field("HRA");
        daField  = field("DA");
        pfField  = field("PF");
        hraField.setDisable(true);
        daField .setDisable(true);
        pfField .setDisable(true);

        autoCalculateCheck.setOnAction(e -> {
            boolean auto = autoCalculateCheck.isSelected();
            hraField.setDisable(auto);
            daField .setDisable(auto);
            pfField .setDisable(auto);
            if (auto) calcAllowances();
        });

        // Live preview listeners
        basicSalaryField.textProperty().addListener((o, a, b) -> { if (autoCalculateCheck.isSelected()) calcAllowances(); refreshPreview(); });
        hraField.textProperty().addListener((o, a, b) -> refreshPreview());
        daField .textProperty().addListener((o, a, b) -> refreshPreview());
        pfField .textProperty().addListener((o, a, b) -> refreshPreview());

        Label info = new Label("Salary = Basic + HRA + DA − PF");
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        dynamicFieldsContainer.getChildren().addAll(
            row("Basic (₹)", basicSalaryField),
            autoCalculateCheck,
            row("HRA (₹)",   hraField),
            row("DA (₹)",    daField),
            row("PF (₹)",    pfField),
            info
        );
    }

    private void setupPartTimeFields() {
        hoursWorkedField  = field("Hours Worked");
        ratePerHourField  = field("Rate per Hour (₹)");

        hoursWorkedField .textProperty().addListener((o, a, b) -> refreshPreview());
        ratePerHourField .textProperty().addListener((o, a, b) -> refreshPreview());

        Label info = new Label("Salary = Hours × Rate per Hour");
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        dynamicFieldsContainer.getChildren().addAll(
            row("Hours Worked",     hoursWorkedField),
            row("Rate per Hour (₹)", ratePerHourField),
            info
        );
    }

    private void calcAllowances() {
        try {
            double b = Double.parseDouble(basicSalaryField.getText().trim());
            hraField.setText(String.format("%.2f", b * 0.40));
            daField .setText(String.format("%.2f", b * 0.15));
            pfField .setText(String.format("%.2f", b * 0.12));
        } catch (NumberFormatException ignored) {}
    }

    private void refreshPreview() {
        try {
            if ("Full-Time".equals(employeeTypeCombo.getValue())) {
                double basic = parse(basicSalaryField);
                double hra   = parse(hraField);
                double da    = parse(daField);
                double pf    = parse(pfField);
                double gross = basic + hra + da;
                double net   = gross - pf;
                previewGross     .setText(FormatterUtil.formatCurrency(gross));
                previewDeductions.setText(FormatterUtil.formatCurrency(pf));
                previewNet       .setText(FormatterUtil.formatCurrency(net));
            } else {
                double hrs  = parse(hoursWorkedField);
                double rate = parse(ratePerHourField);
                double net  = hrs * rate;
                previewGross     .setText(FormatterUtil.formatCurrency(net));
                previewDeductions.setText("₹0.00");
                previewNet       .setText(FormatterUtil.formatCurrency(net));
            }
        } catch (Exception ignored) {
            previewGross.setText("—");
            previewDeductions.setText("—");
            previewNet.setText("—");
        }
    }

    private double parse(TextField f) {
        if (f == null) return 0;
        try { return Double.parseDouble(f.getText().trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    // ── Add employee ──────────────────────────────────────────────────────

    private void addEmployee() {
        try {
            String empId = empIdField.getText().trim();
            String name  = nameField .getText().trim();

            if (empId.isEmpty() || name.isEmpty()) {
                result("Please fill in Employee ID and Name.", false); return;
            }
            if (!FormatterUtil.isValidEmployeeId(empId)) {
                result("Invalid ID — use letters, numbers, underscore or hyphen only.", false); return;
            }
            if (!FormatterUtil.isValidName(name)) {
                result("Name should contain letters and spaces only.", false); return;
            }

            Employee employee;
            if ("Full-Time".equals(employeeTypeCombo.getValue())) {
                employee = createFT(empId, name);
            } else {
                employee = createPT(empId, name);
            }
            if (employee == null) return;

            if (employeeService.addEmployee(employee)) {
                result("✔  " + name + " added  |  Net salary: " +
                       FormatterUtil.formatCurrency(employee.calculateSalary()), true);
                clearForm();
                empIdField.setText(employeeService.generateNextEmployeeId());
            } else {
                result("Employee ID '" + empId + "' already exists.", false);
            }
        } catch (NumberFormatException e) {
            result("Please enter valid numeric values for salary fields.", false);
        }
    }

    private FullTimeEmployee createFT(String id, String name) {
        double basic = Double.parseDouble(basicSalaryField.getText().trim());
        double hra   = Double.parseDouble(hraField.getText().trim());
        double da    = Double.parseDouble(daField .getText().trim());
        double pf    = Double.parseDouble(pfField .getText().trim());
        if (basic <= 0) { result("Basic salary must be greater than zero.", false); return null; }
        return new FullTimeEmployee(id, name, basic, hra, da, pf);
    }

    private PartTimeEmployee createPT(String id, String name) {
        int    hours = Integer.parseInt(hoursWorkedField.getText().trim());
        double rate  = Double.parseDouble(ratePerHourField.getText().trim());
        if (hours <= 0 || rate <= 0) { result("Hours and rate must be greater than zero.", false); return null; }
        return new PartTimeEmployee(id, name, hours, rate);
    }

    private void clearForm() {
        nameField.clear();
        if (basicSalaryField != null) basicSalaryField.clear();
        if (hraField  != null) hraField.clear();
        if (daField   != null) daField .clear();
        if (pfField   != null) pfField .clear();
        if (hoursWorkedField != null) hoursWorkedField.clear();
        if (ratePerHourField != null) ratePerHourField.clear();
        resultLabel.setText("");
        employeeTypeCombo.setValue("Full-Time");
        updateDynamicFields();
        previewGross.setText("—");
        previewDeductions.setText("—");
        previewNet.setText("—");
    }

    private void result(String msg, boolean ok) {
        resultLabel.setText(msg);
        resultLabel.setTextFill(ok ? Color.web("#1e8449") : Color.web("#c0392b"));
    }

    // ── Layout helpers ────────────────────────────────────────────────────

    private TextField field(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.setPrefWidth(280);
        t.setStyle(
            "-fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6;" +
            "-fx-border-color: #dde1e7; -fx-border-radius: 6; -fx-border-width: 1;"
        );
        return t;
    }

    private HBox row(String labelText, Control control) {
        HBox r = new HBox(14);
        r.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Arial", 13));
        lbl.setTextFill(Color.web("#555"));
        lbl.setMinWidth(130);
        r.getChildren().addAll(lbl, control);
        return r;
    }

    private Button btn(String text, String color) {
        Button b = new Button(text);
        String base  = "-fx-background-color:" + color + ";-fx-text-fill:white;-fx-font-size:13px;" +
                       "-fx-padding:8 18;-fx-background-radius:6;-fx-cursor:hand;";
        String hover = "-fx-background-color:derive(" + color + ",-12%);-fx-text-fill:white;-fx-font-size:13px;" +
                       "-fx-padding:8 18;-fx-background-radius:6;-fx-cursor:hand;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited (e -> b.setStyle(base));
        return b;
    }

    private VBox previewRow(String label, Label valueLabel, String color) {
        VBox box = new VBox(3);
        box.setPadding(new Insets(8, 12, 8, 12));
        box.setStyle("-fx-background-color: derive(" + color + ", 90%); -fx-background-radius: 8;");

        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", 12));
        lbl.setTextFill(Color.web("#7f8c8d"));

        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        valueLabel.setTextFill(Color.web(color));

        box.getChildren().addAll(lbl, valueLabel);
        return box;
    }
}
