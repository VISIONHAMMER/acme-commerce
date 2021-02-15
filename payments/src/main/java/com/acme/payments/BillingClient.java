package com.acme.payments;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BillingClient {

    private final RestClient restClient;

    public BillingClient(RestClient.Builder builder, @Value("${clients.billing.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public Invoice issueInvoice(String orderId, long amountCents, List<PaymentRequest.Line> lines) {
        try {
            return restClient.post()
                    .uri("/invoices")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new InvoiceRequest(orderId, amountCents, lines))
                    .retrieve()
                    .body(Invoice.class);
        } catch (RestClientException e) {
            throw new DownstreamException("billing", e);
        }
    }

    record InvoiceRequest(String orderId, long amountCents, List<PaymentRequest.Line> lines) {
    }

    public record Invoice(String invoiceNumber, long totalCents) {
    }
}
