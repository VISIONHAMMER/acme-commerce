package com.acme.orders;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogRepository {

    private final JdbcClient jdbc;

    public CatalogRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Current prices for the given SKUs. Unknown SKUs are absent from the result.
     */
    public Map<String, BigDecimal> pricesOf(Collection<String> skus) {
        return jdbc.sql("SELECT sku, price FROM products WHERE sku IN (:skus)")
                .param("skus", skus)
                .query((rs, rowNum) -> Map.entry(rs.getString("sku"), rs.getBigDecimal("price")))
                .list()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
