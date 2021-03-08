package com.acme.gateway;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OrdersClient {

    private final RestClient restClient;

    public OrdersClient(RestClient.Builder builder, @Value("${clients.orders.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public String placeOrder(String customerEmail, List<OrderItem> items) {
        try {
            return restClient.post()
                    .uri("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new PlaceOrder(customerEmail, items))
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException e) {
            throw e;
        } catch (RestClientException e) {
            throw new DownstreamException("orders", e);
        }
    }

    public record OrderItem(String sku, int quantity) {
    }

    record PlaceOrder(String customerEmail, List<OrderItem> items) {
    }
}
