package com.acme.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class LegacyErpClient {

    private final RestClient restClient;

    public LegacyErpClient(RestClient.Builder builder, @Value("${clients.legacy-erp.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public void recordPosting(String orderId, long amountCents) {
        try {
            restClient.post()
                    .uri("/postings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new Posting(orderId, amountCents))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new DownstreamException("legacy-erp", e);
        }
    }

    record Posting(String orderId, long amountCents) {
    }
}
