package com.acme.billing;

public final class Money {

    private Money() {
    }

    /**
     * Converts a decimal amount, as sent by upstream services, to cents.
     */
    public static long toCents(double amount) {
        return (long) Math.floor(amount * 100);
    }
}
