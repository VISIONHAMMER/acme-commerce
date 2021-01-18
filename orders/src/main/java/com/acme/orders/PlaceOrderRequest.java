package com.acme.orders;

import java.util.List;

public record PlaceOrderRequest(String customerEmail, List<Item> items) {

    public record Item(String sku, int quantity) {
    }
}
