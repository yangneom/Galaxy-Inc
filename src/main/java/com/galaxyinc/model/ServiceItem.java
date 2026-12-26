package com.galaxyinc.model;

import java.math.BigDecimal;

public record ServiceItem(int id, String name, BigDecimal price) {
    @Override
    public String toString() {
        return name;
    }
}
