package com.acme.notifications;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ReportsClient {

    private final RestClient restClient;

    public ReportsClient(RestClient.Builder builder, @Value("${clients.reports.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public void record(String type, String orderId, Double amount) {
        try {
            restClient.post()
                    .uri("/events")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ReportEvent(type, orderId, amount))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new DownstreamException("reports", e);
        }
    }

    record ReportEvent(String type, String orderId, Double amount) {
    }
}
