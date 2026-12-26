package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Employee;
import com.galaxyinc.model.User;
import java.time.LocalDate;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class EmployeesView extends VBox {
    private final Services services;
    private final User user;
    private final TableView<Employee> table = Ui.table("No employees yet.");
    private final TextField name = new TextField();
    private final TextField position = new TextField();
    private final TextField rate = new TextField();
    private final DatePicker hired = new DatePicker(LocalDate.now());

    EmployeesView(Services services, User user) {
        this.services = services;
        this.user = user;
        Ui.column(table, "Name", 220, Employee::fullName);
        Ui.column(table, "Position", 180, Employee::position);
        Ui.column(table, "Daily rate", 110, e -> Ui.peso(e.dailyRate()));
        Ui.column(table, "Hired", 120, Employee::hiredOn);
        table.getSelectionModel().selectedItemProperty().addListener((list, old, employee) -> {
            if (employee != null) {
                name.setText(employee.fullName());
                position.setText(employee.position());
                rate.setText(employee.dailyRate().toPlainString());
                hired.setValue(employee.hiredOn());
            }
        });

        getChildren().add(Ui.page("Employees", table,
                Ui.row(Ui.form("Name", name, "Position", position), Ui.form("Daily rate", rate, "Hired on", hired)),
                Ui.row(Ui.button("Add as new", () -> save(null)),
                        Ui.button("Save changes", () -> save(Ui.selected(table).id())),
                        Ui.secondary("Remove", () -> {
                            Employee employee = Ui.selected(table);
                            if (Ui.confirm("Remove " + employee.fullName() + "? Payslips are kept.")) {
                                services.employees.remove(user, employee.id());
                                refresh();
                            }
                        }))));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
        refresh();
    }

    private void save(Integer id) {
        services.employees.save(user, id, name.getText(), position.getText(), rate.getText(), hired.getValue());
        refresh();
    }

    private void refresh() {
        table.getItems().setAll(services.employees.employees(user));
    }
}
