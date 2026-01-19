package com.acme.gateway;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

@WebMvcTest(GatewayController.class)
class GatewayControllerTest {

    private static final String ORDER_BODY = "{\"items\":[{\"sku\":\"ACME-MUG-01\",\"quantity\":2}]}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthClient authClient;

    @MockitoBean
    private OrdersClient ordersClient;

    @MockitoBean
    private InventoryClient inventoryClient;

    @Test
    void listsInventory() throws Exception {
        when(inventoryClient.listProducts()).thenReturn("[{\"sku\":\"ACME-MUG-01\"}]");

        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(header().exists(RequestIdFilter.HEADER))
                .andExpect(jsonPath("$[0].sku").value("ACME-MUG-01"));
    }

    @Test
    void placesOrderForAuthenticatedCustomer() throws Exception {
        when(authClient.subjectOf("valid-token")).thenReturn(Optional.of("shopper@example.com"));
        when(ordersClient.placeOrder(eq("shopper@example.com"), anyList())).thenReturn("{\"status\":\"PAID\"}");

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void rejectsOrderWithoutToken() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(ORDER_BODY))
                .andExpect(status().isUnauthorized());

        verify(ordersClient, never()).placeOrder(eq("shopper@example.com"), anyList());
    }

    @Test
    void rejectsOrderWithUnknownToken() throws Exception {
        when(authClient.subjectOf("expired")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer expired")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mapsDownstreamFailureToBadGateway() throws Exception {
        when(inventoryClient.listProducts())
                .thenThrow(new DownstreamException("inventory", new ResourceAccessException("connection refused")));

        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isBadGateway());
    }
}
