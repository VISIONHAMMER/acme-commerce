package com.acme.payments;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReceiptFormatterTest {

    private final ReceiptFormatter formatter = new ReceiptFormatter();

    @Test
    void rendersAllReceiptFields() {
        String receipt = formatter.format("pay-123", "order-456", "INV-000042", 4900);

        assertThat(receipt).isEqualTo("""
                Acme Commerce receipt
                Payment: pay-123
                Order:   order-456
                Invoice: INV-000042
                Total:   USD 49.00
                Thank you for shopping with Acme.""");
    }

    @Test
    void padsCents() {
        assertThat(ReceiptFormatter.formatAmount(1205)).isEqualTo("USD 12.05");
        assertThat(ReceiptFormatter.formatAmount(7)).isEqualTo("USD 0.07");
    }

    @Test
    void leavesPlaceholderLikeValuesUntouched() {
        String receipt = formatter.format("${orderId}", "order-456", "INV-1", 100);

        assertThat(receipt).contains("Payment: ${orderId}");
    }
}
