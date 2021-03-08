package com.acme.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = InventoryClient.class, properties = "clients.inventory.url=http://inventory.test")
class InventoryClientTest {

    @Autowired
    private InventoryClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void readsProductsFromInventory() {
        server.expect(requestTo("http://inventory.test/inventory"))
                .andRespond(withSuccess("[{\"sku\":\"ACME-MUG-01\"}]", MediaType.APPLICATION_JSON));

        assertThat(client.listProducts()).contains("ACME-MUG-01");
    }
}
