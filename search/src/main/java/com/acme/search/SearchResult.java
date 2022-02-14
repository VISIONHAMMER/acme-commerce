package com.acme.search;

import java.math.BigDecimal;

public record SearchResult(String sku, String name, BigDecimal price) {
}
