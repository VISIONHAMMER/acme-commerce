package com.acme.inventory;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    private static final Product MUG = new Product("ACME-MUG-01", "Enamel mug", new BigDecimal("12.50"), 40);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository products;

    @Test
    void listsListedProducts() throws Exception {
        when(products.findListed()).thenReturn(List.of(MUG));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("ACME-MUG-01"))
                .andExpect(jsonPath("$[0].price").value(12.50))
                .andExpect(jsonPath("$[0].stock").value(40));
    }

    @Test
    void returnsProductBySku() throws Exception {
        when(products.findListedBySku("ACME-MUG-01")).thenReturn(Optional.of(MUG));

        mockMvc.perform(get("/inventory/ACME-MUG-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Enamel mug"));
    }

    @Test
    void returnsNotFoundForUnknownSku() throws Exception {
        when(products.findListedBySku("NOPE")).thenReturn(Optional.empty());

        mockMvc.perform(get("/inventory/NOPE")).andExpect(status().isNotFound());
    }
}
