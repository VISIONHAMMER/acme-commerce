package com.acme.inventory;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcClient jdbc;

    public ProductRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Product> findListed() {
        return jdbc.sql("SELECT sku, name, price, stock FROM products WHERE listed ORDER BY name")
                .query(Product.class)
                .list();
    }

    public Optional<Product> findListedBySku(String sku) {
        return jdbc.sql("SELECT sku, name, price, stock FROM products WHERE listed AND sku = :sku")
                .param("sku", sku)
                .query(Product.class)
                .optional();
    }
}
