package com.company.payroll.view;

import com.company.payroll.model.Employee;
import com.company.payroll.model.FullTimeEmployee;
import com.company.payroll.service.EmployeeService;
import com.company.payroll.util.FormatterUtil;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dashboard view showing summary statistics and overview.
 */
public class DashboardView extends VBox {

    private EmployeeService employeeService;
    private Label totalEmployeesLabel;
    private Label fullTimeLabel;
    private Label partTimeLabel;
    private Label totalPayrollLabel;
    private Label avgSalaryLabel;
    private VBox recentEmployeesBox;

    public DashboardView() {
        this.employeeService = EmployeeService.getInstance();
        initializeUI();
        refreshStats();
    }

    private void initializeUI() {
        setSpacing(0);
        setPadding(new Insets(0));
        setStyle("-fx-background-color: #f0f2f5;");

        HBox pageHeader = new HBox();
        pageHeader.setPadding(new Insets(24, 30, 20, 30));
        pageHeader.setAlignment(Pos.CENTER_LEFT);

        VBox headerText = new VBox(3);
        Label titleLabel = new Label("Dashboard");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.web("#1a252f"));

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        Label dateLabel = new Label(today);
        dateLabel.setFont(Font.font("Arial", 13));
        dateLabel.setTextFill(Color.web("#7f8c8d"));
        headerText.getChildren().addAll(titleLabel, dateLabel);
        pageHeader.getChildren().add(headerText);

        HBox statsRow = new HBox(16);
        statsRow.setPadding(new Insets(0, 30, 20, 30));
        statsRow.setAlignment(Pos.CENTER_LEFT);

        totalEmployeesLabel = new Label("0");
        fullTimeLabel       = new Label("0");
        partTimeLabel       = new Label("0");
        totalPayrollLabel   = new Label("0");
        avgSalaryLabel      = new Label("0");

        statsRow.getChildren().addAll(
            createCard("Total Employees", totalEmployeesLabel, "#3498db", "👤"),
            createCard("Full-Time",        fullTimeLabel,       "#27ae60", "🏢"),
            createCard("Part-Time",        partTimeLabel,       "#9b59b6", "🕐"),
            createCard("Total Payroll",    totalPayrollLabel,   "#e74c3c", "💸"),
            createCard("Avg. Salary",      avgSalaryLabel,      "#f39c12", "📈")
        );

        HBox bottomRow = new HBox(20);
        bottomRow.setPadding(new Insets(0, 30, 24, 30));

        VBox formulaCard = new VBox(14);
        formulaCard.setPadding(new Insets(20));
        formulaCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        formulaCard.setPrefWidth(340);

        Label formulaTitle = new Label("Salary Formulas");
        formulaTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        formulaTitle.setTextFill(Color.web("#2c3e50"));

        formulaCard.getChildren().addAll(
            formulaTitle,
            formulaItem("Full-Time",  "Basic + HRA (40%) + DA (15%) − PF (12%)", "#27ae60"),
            formulaItem("Part-Time",  "Hours Worked × Rate per Hour",             "#9b59b6"),
            formulaItem("HRA",        "House Rent Allowance = 40% of Basic",      "#3498db"),
            formulaItem("DA",         "Dearness Allowance = 15% of Basic",        "#3498db"),
            formulaItem("PF",         "Provident Fund = 12% of Basic",            "#e74c3c")
        );

        VBox recentCard = new VBox(12);
        recentCard.setPadding(new Insets(20));
        recentCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
        );
        HBox.setHgrow(recentCard, Priority.ALWAYS);

        Label recentTitle = new Label("Employee Overview");
        recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        recentTitle.setTextFill(Color.web("#2c3e50"));

        recentEmployeesBox = new VBox(8);
        recentCard.getChildren().addAll(recentTitle, recentEmployeesBox);

        bottomRow.getChildren().addAll(formulaCard, recentCard);

        VBox content = new VBox(pageHeader, statsRow, bottomRow);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().add(scroll);
    }

    private VBox createCard(String title, Label valueLabel, String color, String icon) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);" +
            "-fx-border-color: " + color + "; -fx-border-width: 0 0 0 4;" +
            "-fx-border-radius: 0 10 10 0;"
        );
        HBox.setHgrow(card, Priority.ALWAYS);

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.setFont(Font.font(18));
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", 12));
        titleLbl.setTextFill(Color.web("#7f8c8d"));
        topRow.getChildren().addAll(iconLbl, titleLbl);

        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));

        card.getChildren().addAll(topRow, valueLabel);
        return card;
    }

    private HBox formulaItem(String label, String formula, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 10, 6, 10));
        row.setStyle("-fx-background-color: derive(" + color + ", 90%); -fx-background-radius: 6;");

        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        lbl.setTextFill(Color.web(color));
        lbl.setMinWidth(72);

        Label fml = new Label(formula);
        fml.setFont(Font.font("Arial", 12));
        fml.setTextFill(Color.web("#555"));
        fml.setWrapText(true);

        row.getChildren().addAll(lbl, fml);
        return row;
    }

    public void refreshStats() {
        List<Employee> employees = employeeService.getAllEmployees();
        int total   = employees.size();
        long ft     = employees.stream().filter(e -> e instanceof FullTimeEmployee).count();
        long pt     = total - ft;
        double pay  = employees.stream().mapToDouble(Employee::calculateSalary).sum();
        double avg  = total > 0 ? pay / total : 0;

        totalEmployeesLabel.setText(String.valueOf(total));
        fullTimeLabel.setText(String.valueOf(ft));
        partTimeLabel.setText(String.valueOf(pt));
        totalPayrollLabel.setText(FormatterUtil.formatCurrency(pay));
        avgSalaryLabel.setText(FormatterUtil.formatCurrency(avg));

        recentEmployeesBox.getChildren().clear();
        List<Employee> recent = employees.subList(0, Math.min(6, employees.size()));
        if (recent.isEmpty()) {
            Label empty = new Label("No employees yet — add one to get started!");
            empty.setTextFill(Color.web("#aaa"));
            empty.setFont(Font.font("Arial", 13));
            recentEmployeesBox.getChildren().add(empty);
        } else {
            for (Employee emp : recent) {
                recentEmployeesBox.getChildren().add(buildEmployeeRow(emp));
            }
            if (employees.size() > 6) {
                Label more = new Label("+ " + (employees.size() - 6) + " more — see Employee List");
                more.setFont(Font.font("Arial", 12));
                more.setTextFill(Color.web("#3498db"));
                recentEmployeesBox.getChildren().add(more);
            }
        }
    }

    private HBox buildEmployeeRow(Employee emp) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 12));
        row.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 6;");

        Label avatar = new Label(getInitials(emp.getName()));
        avatar.setPrefSize(36, 36);
        avatar.setAlignment(Pos.CENTER);
        String avatarBg = emp instanceof FullTimeEmployee ? "#d5e8d4" : "#e1d5e7";
        String avatarFg = emp instanceof FullTimeEmployee ? "#27ae60" : "#9b59b6";
        avatar.setStyle(
            "-fx-background-color: " + avatarBg + "; -fx-background-radius: 18;" +
            "-fx-font-weight: bold; -fx-font-size: 12;"
        );
        avatar.setTextFill(Color.web(avatarFg));

        VBox info = new VBox(2);
        Label name = new Label(emp.getName());
        name.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        name.setTextFill(Color.web("#2c3e50"));

        Label id = new Label(emp.getEmpId() + "  •  " + emp.getEmployeeType());
        id.setFont(Font.font("Arial", 11));
        id.setTextFill(Color.web("#95a5a6"));
        info.getChildren().addAll(name, id);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label salary = new Label(FormatterUtil.formatCurrency(emp.calculateSalary()));
        salary.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        salary.setTextFill(Color.web("#27ae60"));

        row.getChildren().addAll(avatar, info, spacer, salary);
        return row;
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
