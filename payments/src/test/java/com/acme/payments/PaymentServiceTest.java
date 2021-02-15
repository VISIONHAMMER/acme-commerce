package com.acme.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

class PaymentServiceTest {

    private static final PaymentRequest REQUEST = new PaymentRequest("order-1", 2550, "shopper@example.com",
            List.of(new PaymentRequest.Line("ACME-MUG-01", new BigDecimal("12.75"), 2)));

    private final BillingClient billing = mock(BillingClient.class);
    private final LegacyErpClient erp = mock(LegacyErpClient.class);
    private final NotificationsClient notifications = mock(NotificationsClient.class);
    private final PaymentService service = new PaymentService(billing, erp, notifications, new ReceiptFormatter());

    @Test
    void invoicesPostsToErpAndSendsReceipt() {
        when(billing.issueInvoice(eq("order-1"), eq(2550L), any()))
                .thenReturn(new BillingClient.Invoice("INV-000001", 2550));

        PaymentResult result = service.capture(REQUEST);

        assertThat(result.status()).isEqualTo("CAPTURED");
        assertThat(result.invoiceNumber()).isEqualTo("INV-000001");
        assertThat(result.receipt()).contains("Total:   USD 25.50");
        verify(erp).recordPosting("order-1", 2550);
        verify(notifications).sendReceipt(eq("order-1"), eq("shopper@example.com"), contains("INV-000001"));
    }

    @Test
    void stopsWhenBillingFails() {
        when(billing.issueInvoice(anyString(), anyLong(), any()))
                .thenThrow(new DownstreamException("billing", new ResourceAccessException("down")));

        assertThatThrownBy(() -> service.capture(REQUEST)).isInstanceOf(DownstreamException.class);

        verify(erp, never()).recordPosting(anyString(), anyLong());
        verify(notifications, never()).sendReceipt(anyString(), anyString(), anyString());
    }

    @Test
    void rejectsNonPositiveAmount() {
        PaymentRequest zero = new PaymentRequest("order-1", 0, "shopper@example.com", List.of());

        assertThatThrownBy(() -> service.capture(zero)).isInstanceOf(IllegalArgumentException.class);
    }
}
