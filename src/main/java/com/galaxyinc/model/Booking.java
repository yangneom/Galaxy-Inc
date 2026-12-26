package com.galaxyinc.model;

import java.time.LocalDate;

public record Booking(int id, String customerName, String serviceName, LocalDate date, int hour, String status) {
}
