package com.galaxyinc.model;

import java.math.BigDecimal;

public record Payslip(int id, String employeeName, String month, BigDecimal daysWorked, BigDecimal overtimeHours, BigDecimal deductions, BigDecimal netPay) {
}
