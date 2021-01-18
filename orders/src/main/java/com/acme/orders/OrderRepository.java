package com.acme.orders;

import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcClient jdbc;

    public OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Order order) {
        jdbc.sql("""
                        INSERT INTO orders (id, customer_email, amount_cents, status, created_at)
                        VALUES (:id, :customerEmail, :amountCents, :status, :createdAt)
                        """)
                .param("id", order.id())
                .param("customerEmail", order.customerEmail())
                .param("amountCents", order.amountCents())
                .param("status", order.status().name())
                .param("createdAt", Timestamp.from(order.createdAt()))
                .update();
    }

    public void updateStatus(UUID id, OrderStatus status) {
        jdbc.sql("UPDATE orders SET status = :status WHERE id = :id")
                .param("status", status.name())
                .param("id", id)
                .update();
    }

    public Optional<Order> findById(UUID id) {
        return jdbc.sql("SELECT id, customer_email, amount_cents, status, created_at FROM orders WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> new Order(
                        rs.getObject("id", UUID.class),
                        rs.getString("customer_email"),
                        rs.getLong("amount_cents"),
                        OrderStatus.valueOf(rs.getString("status")),
                        rs.getTimestamp("created_at").toInstant()))
                .optional();
    }
}
