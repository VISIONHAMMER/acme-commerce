package com.acme.billing;

public class InvoiceTotalMismatchException extends RuntimeException {

    private final String orderId;
    private final long expectedCents;
    private final long invoicedCents;

    public InvoiceTotalMismatchException(String orderId, long expectedCents, long invoicedCents) {
        super("Invoice total does not match payment amount");
        this.orderId = orderId;
        this.expectedCents = expectedCents;
        this.invoicedCents = invoicedCents;
    }

    public String getOrderId() {
        return orderId;
    }

    public long getExpectedCents() {
        return expectedCents;
    }

    public long getInvoicedCents() {
        return invoicedCents;
    }
}
