package com.acme.erp;

/**
 * A ledger posting sent to the ERP for a paid order.
 */
public class Posting {

    private long id;
    private String orderId;
    private long amountCents;

    public Posting() {
    }

    public Posting(long id, String orderId, long amountCents) {
        this.id = id;
        this.orderId = orderId;
        this.amountCents = amountCents;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public void setAmountCents(long amountCents) {
        this.amountCents = amountCents;
    }
}
