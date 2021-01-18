package com.acme.orders;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PaymentsClient {

    private final RestClient restClient;

    public PaymentsClient(RestClient.Builder builder, @Value("${clients.payments.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public PaymentResult capture(PaymentRequest request) {
        try {
            return restClient.post()
                    .uri("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PaymentResult.class);
        } catch (RestClientException e) {
            throw new DownstreamException("payments", e);
        }
    }

    public record PaymentRequest(String orderId, long amountCents, String customerEmail, List<Line> lines) {
    }

    public record Line(String sku, BigDecimal unitPrice, int quantity) {
    }

    public record PaymentResult(String paymentId, String status, String invoiceNumber) {
    }
}
