package com.acme.search;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchRepository repository;

    @Test
    void returnsMatchingProducts() throws Exception {
        when(repository.search("mug"))
                .thenReturn(List.of(new SearchResult("ACME-MUG-01", "Enamel mug", new BigDecimal("12.50"))));

        mockMvc.perform(get("/search").param("q", " mug "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("ACME-MUG-01"));
    }

    @Test
    void rejectsTooShortTerms() throws Exception {
        mockMvc.perform(get("/search").param("q", "m")).andExpect(status().isBadRequest());

        verify(repository, never()).search(anyString());
    }

    @Test
    void rejectsTooLongTerms() throws Exception {
        mockMvc.perform(get("/search").param("q", "x".repeat(51))).andExpect(status().isBadRequest());
    }
}
