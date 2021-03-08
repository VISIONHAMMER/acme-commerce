package com.acme.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = OrdersClient.class, properties = "clients.orders.url=http://orders.test")
class OrdersClientTest {

    @Autowired
    private OrdersClient ordersClient;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void sendsCustomerAndItemsToOrders() {
        server.expect(requestTo("http://orders.test/orders"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"customerEmail\":\"shopper@example.com\","
                        + "\"items\":[{\"sku\":\"ACME-MUG-01\",\"quantity\":1}]}"))
                .andRespond(withSuccess("{\"status\":\"PAID\"}", MediaType.APPLICATION_JSON));

        String body = ordersClient.placeOrder("shopper@example.com",
                List.of(new OrdersClient.OrderItem("ACME-MUG-01", 1)));

        assertThat(body).contains("PAID");
    }
}
