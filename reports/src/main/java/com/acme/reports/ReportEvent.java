package com.acme.reports;

public record ReportEvent(String type, String orderId, Double amount) {
}
