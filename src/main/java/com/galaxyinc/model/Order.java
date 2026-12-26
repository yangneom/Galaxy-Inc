package com.galaxyinc.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(int id, String customerName, String status, BigDecimal total, LocalDateTime createdAt, String items) {
}
