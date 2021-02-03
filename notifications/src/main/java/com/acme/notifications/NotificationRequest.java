package com.acme.notifications;

public record NotificationRequest(String orderId, String recipient, String template, String body) {
}
