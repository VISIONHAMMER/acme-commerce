package com.acme.billing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void convertsWholeAmounts() {
        assertThat(Money.toCents(24.00)).isEqualTo(2400);
    }

    @Test
    void convertsQuarterAmounts() {
        assertThat(Money.toCents(12.50)).isEqualTo(1250);
        assertThat(Money.toCents(8.75)).isEqualTo(875);
    }

    @Test
    @Disabled("known bug, used for VisionHammer demos")
    void convertsAmountsThatAreNotExactInBinary() {
        assertThat(Money.toCents(19.99)).isEqualTo(1999);
    }
}
