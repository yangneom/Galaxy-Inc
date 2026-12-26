package com.galaxyinc.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Simplified demonstration formula: daily rate x days, plus overtime at 125% of
 * the hourly rate, minus deductions. It does not compute government contributions.
 */
public final class PayrollCalculator {
    private static final BigDecimal HOURS_PER_DAY = BigDecimal.valueOf(8);
    private static final BigDecimal OVERTIME_RATE = new BigDecimal("1.25");

    private PayrollCalculator() {
    }

    public static BigDecimal netPay(BigDecimal dailyRate, BigDecimal days, BigDecimal overtimeHours, BigDecimal deductions) {
        if (days.signum() < 0 || days.compareTo(BigDecimal.valueOf(31)) > 0) {
            throw new ValidationException("Days worked must be between 0 and 31.");
        }
        if (overtimeHours.signum() < 0 || overtimeHours.compareTo(BigDecimal.valueOf(200)) > 0) {
            throw new ValidationException("Overtime hours must be between 0 and 200.");
        }
        BigDecimal basic = dailyRate.multiply(days);
        BigDecimal overtime = dailyRate.multiply(overtimeHours).multiply(OVERTIME_RATE)
                .divide(HOURS_PER_DAY, 2, RoundingMode.HALF_UP);
        BigDecimal net = basic.add(overtime).subtract(deductions).setScale(2, RoundingMode.HALF_UP);
        if (deductions.signum() < 0 || net.signum() < 0) {
            throw new ValidationException("Deductions cannot be negative or larger than the pay.");
        }
        return net;
    }
}
