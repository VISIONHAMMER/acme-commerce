package com.acme.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder, @Value("${clients.inventory.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public String listProducts() {
        try {
            return restClient.get().uri("/inventory").retrieve().body(String.class);
        } catch (RestClientException e) {
            throw new DownstreamException("inventory", e);
        }
    }
}
