package com.acme.billing;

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

@WebMvcTest(InvoiceController.class)
class InvoiceControllerTest {

    private static final String BODY = "{\"orderId\":\"order-1\",\"amountCents\":1250,"
            + "\"lines\":[{\"sku\":\"ACME-MUG-01\",\"unitPrice\":12.50,\"quantity\":1}]}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvoiceService service;

    @Test
    void issuesInvoice() throws Exception {
        when(service.issue(any())).thenReturn(new Invoice("INV-000001", 1250));

        mockMvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNumber").value("INV-000001"));
    }

    @Test
    void returnsUnprocessableWhenTotalsDiffer() throws Exception {
        when(service.issue(any())).thenThrow(new InvoiceTotalMismatchException("order-1", 1250, 1249));

        mockMvc.perform(post("/invoices").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnprocessableContent());
    }
}
