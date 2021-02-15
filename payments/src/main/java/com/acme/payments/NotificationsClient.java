package com.acme.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificationsClient {

    private final RestClient restClient;

    public NotificationsClient(RestClient.Builder builder, @Value("${clients.notifications.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public void sendReceipt(String orderId, String recipient, String receipt) {
        try {
            restClient.post()
                    .uri("/notifications")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new Notification(orderId, recipient, "payment.receipt", receipt))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new DownstreamException("notifications", e);
        }
    }

    record Notification(String orderId, String recipient, String template, String body) {
    }
}
