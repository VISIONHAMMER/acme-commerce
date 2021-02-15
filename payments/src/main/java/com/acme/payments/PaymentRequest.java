package com.acme.payments;

import java.math.BigDecimal;
import java.util.List;

public record PaymentRequest(String orderId, long amountCents, String customerEmail, List<Line> lines) {

    public record Line(String sku, BigDecimal unitPrice, int quantity) {
    }
}
