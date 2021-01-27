package com.acme.billing;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    private final ReportsClient reports;
    private final AtomicLong sequence = new AtomicLong();

    public InvoiceService(ReportsClient reports) {
        this.reports = reports;
    }

    public Invoice issue(InvoiceRequest request) {
        if (request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("an invoice needs at least one line");
        }
        long totalCents = request.lines().stream()
                .mapToLong(line -> Money.toCents(line.unitPrice()) * line.quantity())
                .sum();
        if (totalCents != request.amountCents()) {
            throw new InvoiceTotalMismatchException(request.orderId(), request.amountCents(), totalCents);
        }

        Invoice invoice = new Invoice(String.format("INV-%06d", sequence.incrementAndGet()), totalCents);
        reports.record("invoice.issued", request.orderId(), totalCents / 100.0);
        log.info("Invoice issued", kv("order_id", request.orderId()), kv("invoice_number", invoice.invoiceNumber()));
        return invoice;
    }
}
