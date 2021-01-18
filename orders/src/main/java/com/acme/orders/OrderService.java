package com.acme.orders;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CatalogRepository catalog;
    private final OrderRepository orders;
    private final PaymentsClient payments;
    private final Clock clock;

    @Autowired
    public OrderService(CatalogRepository catalog, OrderRepository orders, PaymentsClient payments) {
        this(catalog, orders, payments, Clock.systemUTC());
    }

    OrderService(CatalogRepository catalog, OrderRepository orders, PaymentsClient payments, Clock clock) {
        this.catalog = catalog;
        this.orders = orders;
        this.payments = payments;
        this.clock = clock;
    }

    public Order place(PlaceOrderRequest request) {
        List<OrderLine> lines = priceLines(request);
        long amountCents = lines.stream().mapToLong(OrderLine::totalCents).sum();
        Order order = new Order(UUID.randomUUID(), request.customerEmail(), amountCents, OrderStatus.PENDING,
                clock.instant());
        orders.insert(order);

        try {
            payments.capture(new PaymentsClient.PaymentRequest(order.id().toString(), amountCents,
                    order.customerEmail(), lines.stream()
                            .map(l -> new PaymentsClient.Line(l.sku(), l.unitPrice(), l.quantity()))
                            .toList()));
        } catch (DownstreamException e) {
            orders.updateStatus(order.id(), OrderStatus.PAYMENT_FAILED);
            throw e;
        }

        orders.updateStatus(order.id(), OrderStatus.PAID);
        log.info("Order placed", kv("order_id", order.id()), kv("amount_cents", amountCents));
        return order.withStatus(OrderStatus.PAID);
    }

    public Optional<Order> find(UUID id) {
        return orders.findById(id);
    }

    private List<OrderLine> priceLines(PlaceOrderRequest request) {
        if (request.customerEmail() == null || request.customerEmail().isBlank()) {
            throw new InvalidOrderException("customerEmail is required");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new InvalidOrderException("an order needs at least one item");
        }
        if (request.items().stream().anyMatch(item -> item.quantity() <= 0)) {
            throw new InvalidOrderException("quantities must be positive");
        }
        Map<String, BigDecimal> prices = catalog.pricesOf(
                request.items().stream().map(PlaceOrderRequest.Item::sku).distinct().toList());
        return request.items().stream()
                .map(item -> {
                    BigDecimal price = prices.get(item.sku());
                    if (price == null) {
                        throw new InvalidOrderException("unknown sku " + item.sku());
                    }
                    return new OrderLine(item.sku(), price, item.quantity());
                })
                .toList();
    }
}
