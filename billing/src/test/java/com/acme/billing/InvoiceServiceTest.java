package com.acme.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceServiceTest {

    private final ReportsClient reports = mock(ReportsClient.class);
    private final InvoiceService service = new InvoiceService(reports);

    @Test
    void issuesNumberedInvoicesAndReportsThem() {
        InvoiceRequest request = new InvoiceRequest("order-1", 4900, List.of(
                new InvoiceRequest.Line("ACME-MUG-01", 12.50, 2),
                new InvoiceRequest.Line("ACME-TEE-02", 24.00, 1)));

        Invoice first = service.issue(request);
        Invoice second = service.issue(request);

        assertThat(first.invoiceNumber()).isEqualTo("INV-000001");
        assertThat(second.invoiceNumber()).isEqualTo("INV-000002");
        assertThat(first.totalCents()).isEqualTo(4900);
        verify(reports, org.mockito.Mockito.times(2)).record("invoice.issued", "order-1", 49.0);
    }

    @Test
    void rejectsInvoiceWhoseLinesDoNotAddUp() {
        InvoiceRequest request = new InvoiceRequest("order-1", 5000,
                List.of(new InvoiceRequest.Line("ACME-MUG-01", 12.50, 2)));

        assertThatThrownBy(() -> service.issue(request)).isInstanceOf(InvoiceTotalMismatchException.class);
        verify(reports, never()).record(anyString(), anyString(), any());
    }

    @Test
    void rejectsInvoiceWithoutLines() {
        assertThatThrownBy(() -> service.issue(new InvoiceRequest("order-1", 100, List.of())))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
