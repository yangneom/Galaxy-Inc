package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Employee;
import com.galaxyinc.model.Payslip;
import com.galaxyinc.model.User;
import java.time.YearMonth;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class PayrollView extends VBox {
    PayrollView(Services services, User user) {
        TableView<Payslip> table = Ui.table("No payslips yet.");
        Ui.column(table, "Month", 100, Payslip::month);
        Ui.column(table, "Employee", 220, Payslip::employeeName);
        Ui.column(table, "Days", 70, Payslip::daysWorked);
        Ui.column(table, "OT hours", 90, Payslip::overtimeHours);
        Ui.column(table, "Deductions", 110, p -> Ui.peso(p.deductions()));
        Ui.column(table, "Net pay", 130, p -> Ui.peso(p.netPay()));
        Runnable refresh = () -> table.getItems().setAll(services.employees.payslips(user));

        ComboBox<Employee> employee = new ComboBox<>();
        employee.getItems().setAll(services.employees.employees(user));
        TextField month = new TextField(YearMonth.now().toString());
        TextField days = new TextField("22");
        TextField overtime = new TextField("0");
        TextField deductions = new TextField("0");

        getChildren().add(Ui.page("Payroll", table,
                Ui.row(Ui.form("Employee", employee, "Month (YYYY-MM)", month, "Days worked", days),
                        Ui.form("Overtime hours", overtime, "Deductions", deductions)),
                Ui.row(Ui.button("Create payslip", () -> {
                    Ui.info("Net pay: " + Ui.peso(services.employees.createPayslip(user, employee.getValue(),
                            month.getText(), days.getText(), overtime.getText(), deductions.getText())));
                    refresh.run();
                })),
                new Label("Demonstration formula only. Government contributions are not computed.")));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
        refresh.run();
    }
}
