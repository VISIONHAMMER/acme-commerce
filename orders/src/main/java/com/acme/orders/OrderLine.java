package com.acme.orders;

import java.math.BigDecimal;

/**
 * An order line priced from the catalog at the time the order was placed.
 */
public record OrderLine(String sku, BigDecimal unitPrice, int quantity) {

    public long totalCents() {
        return unitPrice.movePointRight(2).longValueExact() * quantity;
    }
}
