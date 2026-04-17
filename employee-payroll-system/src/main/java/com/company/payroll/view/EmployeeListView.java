package com.company.payroll.view;

import com.company.payroll.model.Employee;
import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.model.PartTimeEmployee;
import com.company.payroll.service.EmployeeService;
import com.company.payroll.util.FormatterUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * View for displaying the list of all employees.
 * Uses TableView for displaying employee data with calculated salaries.
 */
public class EmployeeListView extends VBox {

    private TableView<Employee> employeeTable;
    private ObservableList<Employee> employeeData;
    private EmployeeService employeeService;
    private Label statsLabel;
    private TextField searchField;
    private ComboBox<String> filterCombo;

    public EmployeeListView() {
        this.employeeService = EmployeeService.getInstance();
        this.employeeData = FXCollections.observableArrayList();
        initializeUI();
        refreshData();
    }

    private void initializeUI() {
        setSpacing(16);
        setPadding(new Insets(24, 30, 24, 30));
        setStyle("-fx-background-color: #f0f2f5;");

        // ── Page title ───────────────────────────────────────────────────
        Label titleLabel = new Label("Employee Directory");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.web("#1a252f"));

        // ── Toolbar card ─────────────────────────────────────────────────
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 14, 18));
        toolbar.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );

        // Search
        searchField = new TextField();
        searchField.setPromptText("🔍  Search by name...");
        searchField.setPrefWidth(230);
        searchField.setStyle(
            "-fx-font-size: 13px; -fx-padding: 7 10; -fx-background-radius: 6;" +
            "-fx-border-color: #dde1e7; -fx-border-radius: 6; -fx-border-width: 1;"
        );
        // Live search on type
        searchField.textProperty().addListener((obs, old, val) -> {
            if (val.isBlank()) refreshData();
            else {
                employeeData.clear();
                employeeData.addAll(employeeService.searchEmployeesByName(val.trim()));
                updateStats();
            }
        });

        filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("All Types", "Full-Time", "Part-Time");
        filterCombo.setValue("All Types");
        filterCombo.setStyle("-fx-font-size: 13px; -fx-background-radius: 6;");
        filterCombo.setOnAction(e -> applyFilter());

        Button refreshBtn = createBtn("↺  Refresh",        "#27ae60");
        Button deleteBtn  = createBtn("🗑  Delete Selected", "#e74c3c");
        refreshBtn.setOnAction(e -> refreshData());
        deleteBtn .setOnAction(e -> deleteSelectedEmployee());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(
            new Label("Search:"), searchField,
            new Label("  Filter:"), filterCombo,
            spacer, refreshBtn, deleteBtn
        );
        styleToolbarLabel(toolbar);

        // ── Table ────────────────────────────────────────────────────────
        employeeTable = new TableView<>();
        employeeTable.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        employeeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        employeeTable.setRowFactory(tv -> {
            TableRow<Employee> row = new TableRow<>();
            row.setStyle("-fx-cell-size: 44px;");
            row.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (isSelected) row.setStyle("-fx-background-color: #eaf4fb; -fx-cell-size: 44px;");
                else            row.setStyle("-fx-cell-size: 44px;");
            });
            return row;
        });

        // ID column
        TableColumn<Employee, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmpId()));
        idCol.setMinWidth(90);
        styleCol(idCol, "#7f8c8d", false);

        // Name column  — bold
        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getName()));
        nameCol.setMinWidth(160);
        styleCol(nameCol, "#2c3e50", true);

        // Type column — badge-like cell
        TableColumn<Employee, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmployeeType()));
        typeCol.setMinWidth(110);
        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(type);
                badge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
                boolean ft = "Full-Time".equals(type);
                badge.setStyle(
                    "-fx-background-color: " + (ft ? "#d5e8d4" : "#e1d5e7") + ";" +
                    "-fx-text-fill: "         + (ft ? "#1e8449" : "#7d3c98") + ";" +
                    "-fx-padding: 3 10; -fx-background-radius: 12;"
                );
                setGraphic(badge);
                setText(null);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        // Basic Salary
        TableColumn<Employee, String> basicCol = new TableColumn<>("Basic Salary");
        basicCol.setCellValueFactory(cd ->
            new SimpleStringProperty(FormatterUtil.formatCurrency(cd.getValue().getBasicSalary())));
        basicCol.setMinWidth(120);
        styleCol(basicCol, "#555", false);

        // Details (HRA/DA/PF  or  Hours/Rate)
        TableColumn<Employee, String> detailsCol = new TableColumn<>("Allowances / Work Details");
        detailsCol.setCellValueFactory(cd -> {
            Employee emp = cd.getValue();
            String d;
            if (emp instanceof FullTimeEmployee fte) {
                d = String.format("HRA %s  •  DA %s  •  PF %s",
                    FormatterUtil.formatCurrency(fte.getHra()),
                    FormatterUtil.formatCurrency(fte.getDa()),
                    FormatterUtil.formatCurrency(fte.getPf()));
            } else if (emp instanceof PartTimeEmployee pte) {
                d = String.format("%d hrs  ×  %s/hr",
                    pte.getHoursWorked(),
                    FormatterUtil.formatCurrency(pte.getRatePerHour()));
            } else { d = "—"; }
            return new SimpleStringProperty(d);
        });
        detailsCol.setMinWidth(260);
        styleCol(detailsCol, "#666", false);

        // Net Salary — green bold
        TableColumn<Employee, String> salaryCol = new TableColumn<>("Net Salary");
        salaryCol.setCellValueFactory(cd ->
            new SimpleStringProperty(FormatterUtil.formatCurrency(cd.getValue().calculateSalary())));
        salaryCol.setMinWidth(130);
        salaryCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); return; }
                setText(val);
                setFont(Font.font("Arial", FontWeight.BOLD, 13));
                setTextFill(Color.web("#1e8449"));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });

        employeeTable.getColumns().addAll(idCol, nameCol, typeCol, basicCol, detailsCol, salaryCol);
        employeeTable.setItems(employeeData);
        VBox.setVgrow(employeeTable, Priority.ALWAYS);

        // ── Stats bar ────────────────────────────────────────────────────
        statsLabel = new Label();
        statsLabel.setFont(Font.font("Arial", 13));
        statsLabel.setTextFill(Color.web("#7f8c8d"));

        getChildren().addAll(titleLabel, toolbar, employeeTable, statsLabel);
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private void styleToolbarLabel(HBox toolbar) {
        toolbar.getChildren().stream()
            .filter(n -> n instanceof Label)
            .forEach(n -> {
                ((Label) n).setFont(Font.font("Arial", 13));
                ((Label) n).setTextFill(Color.web("#7f8c8d"));
            });
    }

    private void styleCol(TableColumn<Employee, String> col, String hex, boolean bold) {
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty ? null : val);
                setFont(bold ? Font.font("Arial", FontWeight.BOLD, 13) : Font.font("Arial", 13));
                setTextFill(Color.web(hex));
            }
        });
    }

    private Button createBtn(String text, String color) {
        Button b = new Button(text);
        String base = "-fx-background-color:" + color + ";-fx-text-fill:white;" +
                      "-fx-font-size:13px;-fx-padding:7 14;-fx-background-radius:6;-fx-cursor:hand;";
        String hover = "-fx-background-color:derive(" + color + ",-12%);-fx-text-fill:white;" +
                       "-fx-font-size:13px;-fx-padding:7 14;-fx-background-radius:6;-fx-cursor:hand;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited (e -> b.setStyle(base));
        return b;
    }

    // ── data methods ─────────────────────────────────────────────────────

    public void refreshData() {
        searchField.clear();
        filterCombo.setValue("All Types");
        employeeData.setAll(employeeService.getAllEmployees());
        updateStats();
    }

    private void applyFilter() {
        String type = filterCombo.getValue();
        if ("All Types".equals(type)) {
            employeeData.setAll(employeeService.getAllEmployees());
        } else {
            employeeData.setAll(employeeService.getEmployeesByType(type));
        }
        updateStats();
    }

    private void deleteSelectedEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Please select a row to delete.", Alert.AlertType.WARNING); return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete " + selected.getName() + " (" + selected.getEmpId() + ")?",
            ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("This cannot be undone.");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                if (employeeService.deleteEmployee(selected.getEmpId())) {
                    refreshData();
                    alert("Employee deleted successfully.", Alert.AlertType.INFORMATION);
                } else {
                    alert("Failed to delete employee.", Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void updateStats() {
        int n = employeeData.size();
        long ft = employeeData.stream().filter(e -> e instanceof FullTimeEmployee).count();
        long pt = n - ft;
        double total = employeeData.stream().mapToDouble(Employee::calculateSalary).sum();
        statsLabel.setText(String.format(
            "Showing %d employee%s  •  Full-Time: %d  •  Part-Time: %d  •  Total Payroll: %s",
            n, n == 1 ? "" : "s", ft, pt, FormatterUtil.formatCurrency(total)));
    }

    private void alert(String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
