package com.galaxyinc.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Employee(int id, String fullName, String position, BigDecimal dailyRate, LocalDate hiredOn) {
    @Override
    public String toString() {
        return fullName;
    }
}
