package com.galaxyinc.service;

import com.galaxyinc.db.DataException;
import com.galaxyinc.db.Database;
import com.galaxyinc.model.Employee;
import com.galaxyinc.model.Payslip;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Employee records and payslips. Administrators only. */
public class EmployeeService {
    private final Database db;

    public EmployeeService(Database db) {
        this.db = db;
    }

    public List<Employee> employees(User actor) {
        Access.require(actor, Role.ADMIN);
        return db.query("SELECT * FROM employees WHERE active ORDER BY full_name",
                row -> new Employee(row.getInt("id"), row.getString("full_name"), row.getString("position"),
                        row.getBigDecimal("daily_rate"), row.getDate("hired_on").toLocalDate()));
    }

    public void save(User actor, Integer id, String name, String position, String dailyRate, LocalDate hiredOn) {
        Access.require(actor, Role.ADMIN);
        String cleanName = Validation.text(name, "Name", 100);
        String cleanPosition = Validation.text(position, "Position", 60);
        BigDecimal rate = Validation.amount(dailyRate, "Daily rate", false);
        if (hiredOn == null || hiredOn.isAfter(LocalDate.now())) {
            throw new ValidationException("Enter a hire date that is not in the future.");
        }
        if (id == null) {
            db.update("INSERT INTO employees (full_name, position, daily_rate, hired_on) VALUES (?, ?, ?, ?)",
                    cleanName, cleanPosition, rate, hiredOn);
        } else {
            db.update("UPDATE employees SET full_name = ?, position = ?, daily_rate = ?, hired_on = ? WHERE id = ?",
                    cleanName, cleanPosition, rate, hiredOn, id);
        }
    }

    /** Keeps past payslips by marking the employee inactive. */
    public void remove(User actor, int id) {
        Access.require(actor, Role.ADMIN);
        db.update("UPDATE employees SET active = FALSE WHERE id = ?", id);
    }

    public BigDecimal createPayslip(User actor, Employee employee, String month, String days, String overtime, String deductions) {
        Access.require(actor, Role.ADMIN);
        if (employee == null) {
            throw new ValidationException("Choose an employee.");
        }
        try {
            YearMonth.parse(month.trim());
        } catch (DateTimeParseException error) {
            throw new ValidationException("Enter the month as YYYY-MM.");
        }
        BigDecimal daysWorked = Validation.amount(days, "Days worked", true);
        BigDecimal overtimeHours = Validation.amount(overtime, "Overtime hours", true);
        BigDecimal less = Validation.amount(deductions, "Deductions", true);
        BigDecimal net = PayrollCalculator.netPay(employee.dailyRate(), daysWorked, overtimeHours, less);
        try {
            db.update("INSERT INTO payslips (employee_id, pay_month, days_worked, overtime_hours, deductions, net_pay) "
                    + "VALUES (?, ?, ?, ?, ?, ?)", employee.id(), month.trim(), daysWorked, overtimeHours, less, net);
        } catch (DataException error) {
            if (error.isDuplicate()) {
                throw new ValidationException("This employee already has a payslip for that month.");
            }
            throw error;
        }
        return net;
    }

    public List<Payslip> payslips(User actor) {
        Access.require(actor, Role.ADMIN);
        return db.query("SELECT p.*, e.full_name FROM payslips p JOIN employees e ON e.id = p.employee_id "
                        + "ORDER BY p.pay_month DESC, e.full_name",
                row -> new Payslip(row.getInt("id"), row.getString("full_name"), row.getString("pay_month"),
                        row.getBigDecimal("days_worked"), row.getBigDecimal("overtime_hours"),
                        row.getBigDecimal("deductions"), row.getBigDecimal("net_pay")));
    }
}
