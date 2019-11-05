package com.acme.erp;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PostingControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PostingService service = new PostingService(new InMemoryPostingRepository());
        mockMvc = MockMvcBuilders.standaloneSetup(new PostingController(service)).build();
    }

    @Test
    void createsAndReadsPostings() throws Exception {
        mockMvc.perform(post("/postings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"order-7\",\"amountCents\":1250}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("order-7"));

        mockMvc.perform(get("/postings/order-7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amountCents").value(1250));
    }

    @Test
    void returnsBadRequestForInvalidPosting() throws Exception {
        mockMvc.perform(post("/postings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"order-7\",\"amountCents\":0}"))
                .andExpect(status().isBadRequest());
    }
}
