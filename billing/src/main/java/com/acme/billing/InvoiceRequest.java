package com.acme.billing;

import java.util.List;

public record InvoiceRequest(String orderId, long amountCents, List<Line> lines) {

    public record Line(String sku, double unitPrice, int quantity) {
    }
}
