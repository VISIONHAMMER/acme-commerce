package com.acme.reports;

import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final AtomicLong invoicesIssued = new AtomicLong();
    private final AtomicLong notificationsSent = new AtomicLong();
    private final AtomicLong revenueCents = new AtomicLong();

    public void record(ReportEvent event) {
        switch (event.type()) {
            case "invoice.issued" -> {
                invoicesIssued.incrementAndGet();
                revenueCents.addAndGet((long) Math.floor(event.amount() * 100));
            }
            case "notification.sent" -> notificationsSent.incrementAndGet();
            default -> throw new IllegalArgumentException("unknown event type " + event.type());
        }
    }

    public Summary summary() {
        return new Summary(invoicesIssued.get(), notificationsSent.get(), revenueCents.get());
    }
}
