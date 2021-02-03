package com.acme.notifications;

import static net.logstash.logback.argument.StructuredArguments.kv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Delivers customer notifications. In this deployment messages go to the log
 * instead of an email provider.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ReportsClient reports;

    public NotificationService(ReportsClient reports) {
        this.reports = reports;
    }

    public void send(NotificationRequest request) {
        if (request.recipient() == null || request.recipient().isBlank()) {
            throw new IllegalArgumentException("recipient is required");
        }
        log.info("Notification sent", kv("order_id", request.orderId()), kv("template", request.template()),
                kv("channel", "email"));
        reports.record("notification.sent", request.orderId(), null);
    }
}
