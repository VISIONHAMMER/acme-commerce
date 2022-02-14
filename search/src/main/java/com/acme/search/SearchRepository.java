package com.acme.search;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SearchRepository {

    static final int MAX_RESULTS = 20;

    private final JdbcClient jdbc;

    public SearchRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<SearchResult> search(String term) {
        return jdbc.sql("""
                        SELECT sku, name, price FROM products
                        WHERE listed AND (name ILIKE :pattern OR sku ILIKE :pattern)
                        ORDER BY name
                        LIMIT :limit
                        """)
                .param("pattern", "%" + term + "%")
                .param("limit", MAX_RESULTS)
                .query(SearchResult.class)
                .list();
    }
}
