package com.acme.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderLineTest {

    @Test
    void computesLineTotalInCents() {
        assertThat(new OrderLine("ACME-MUG-01", new BigDecimal("12.50"), 3).totalCents()).isEqualTo(3750);
    }

    @Test
    void keepsCentsExactForAnyPrice() {
        assertThat(new OrderLine("ACME-GIFT-1999", new BigDecimal("19.99"), 1).totalCents()).isEqualTo(1999);
    }
}
