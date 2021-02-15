package com.acme.payments;

import java.util.Locale;
import java.util.Map;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Component;

/**
 * Renders the plain-text receipt sent to customers after a successful payment.
 */
@Component
public class ReceiptFormatter {

    static final String TEMPLATE = """
            Acme Commerce receipt
            Payment: ${paymentId}
            Order:   ${orderId}
            Invoice: ${invoiceNumber}
            Total:   ${total}
            Thank you for shopping with Acme.""";

    public String format(String paymentId, String orderId, String invoiceNumber, long amountCents) {
        Map<String, String> values = Map.of(
                "paymentId", paymentId,
                "orderId", orderId,
                "invoiceNumber", invoiceNumber,
                "total", formatAmount(amountCents));
        StringSubstitutor substitutor = new StringSubstitutor(values);
        substitutor.setDisableSubstitutionInValues(true);
        return substitutor.replace(TEMPLATE);
    }

    static String formatAmount(long amountCents) {
        return String.format(Locale.ROOT, "USD %d.%02d", amountCents / 100, amountCents % 100);
    }
}
