package com.galaxyinc.model;

import java.math.BigDecimal;

public record Product(int id, String name, String category, BigDecimal price, int stock, int reorderLevel) {
    public boolean isLow() {
        return stock <= reorderLevel;
    }
}
