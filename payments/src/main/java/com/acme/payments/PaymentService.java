package com.acme.payments;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final BillingClient billing;
    private final LegacyErpClient erp;
    private final NotificationsClient notifications;
    private final ReceiptFormatter receipts;

    public PaymentService(BillingClient billing, LegacyErpClient erp, NotificationsClient notifications,
            ReceiptFormatter receipts) {
        this.billing = billing;
        this.erp = erp;
        this.notifications = notifications;
        this.receipts = receipts;
    }

    public PaymentResult capture(PaymentRequest request) {
        if (request.amountCents() <= 0) {
            throw new IllegalArgumentException("amountCents must be positive");
        }
        String paymentId = UUID.randomUUID().toString();
        BillingClient.Invoice invoice = billing.issueInvoice(request.orderId(), request.amountCents(),
                request.lines());
        erp.recordPosting(request.orderId(), request.amountCents());

        String receipt = receipts.format(paymentId, request.orderId(), invoice.invoiceNumber(),
                request.amountCents());
        notifications.sendReceipt(request.orderId(), request.customerEmail(), receipt);

        log.info("Payment captured", kv("order_id", request.orderId()), kv("payment_id", paymentId),
                kv("amount_cents", request.amountCents()));
        return new PaymentResult(paymentId, "CAPTURED", invoice.invoiceNumber(), receipt);
    }
}
