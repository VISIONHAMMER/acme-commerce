package com.acme.orders;

import java.time.Instant;
import java.util.UUID;

public record Order(UUID id, String customerEmail, long amountCents, OrderStatus status, Instant createdAt) {

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, customerEmail, amountCents, newStatus, createdAt);
    }
}
