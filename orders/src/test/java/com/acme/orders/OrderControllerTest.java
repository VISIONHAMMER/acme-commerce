package com.acme.orders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String BODY = "{\"customerEmail\":\"shopper@example.com\","
            + "\"items\":[{\"sku\":\"ACME-MUG-01\",\"quantity\":1}]}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;

    @Test
    void placesOrder() throws Exception {
        Order order = new Order(UUID.randomUUID(), "shopper@example.com", 1250, OrderStatus.PAID, Instant.now());
        when(service.place(any())).thenReturn(order);

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.amountCents").value(1250));
    }

    @Test
    void returnsBadRequestForInvalidOrder() throws Exception {
        when(service.place(any())).thenThrow(new InvalidOrderException("unknown sku NOPE"));

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("unknown sku NOPE"));
    }

    @Test
    void returnsBadGatewayWhenPaymentFails() throws Exception {
        when(service.place(any())).thenThrow(new DownstreamException("payments", new ResourceAccessException("x")));

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadGateway());
    }

    @Test
    void returnsNotFoundForUnknownOrder() throws Exception {
        when(service.find(any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }
}
