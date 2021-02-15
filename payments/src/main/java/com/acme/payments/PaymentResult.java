package com.acme.payments;

public record PaymentResult(String paymentId, String status, String invoiceNumber, String receipt) {
}
