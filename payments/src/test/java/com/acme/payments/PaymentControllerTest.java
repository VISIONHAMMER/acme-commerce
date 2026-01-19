package com.acme.payments;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    private static final String BODY = "{\"orderId\":\"order-1\",\"amountCents\":1250,"
            + "\"customerEmail\":\"shopper@example.com\","
            + "\"lines\":[{\"sku\":\"ACME-MUG-01\",\"unitPrice\":12.50,\"quantity\":1}]}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService service;

    @Test
    void capturesPayment() throws Exception {
        when(service.capture(any())).thenReturn(new PaymentResult("pay-1", "CAPTURED", "INV-1", "receipt"));

        mockMvc.perform(post("/payments").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").value("pay-1"));
    }

    @Test
    void returnsBadGatewayWhenDownstreamFails() throws Exception {
        when(service.capture(any()))
                .thenThrow(new DownstreamException("billing", new ResourceAccessException("down")));

        mockMvc.perform(post("/payments").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadGateway());
    }
}
