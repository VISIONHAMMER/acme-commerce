package com.acme.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.ResourceAccessException;

class OrderServiceTest {

    private final CatalogRepository catalog = mock(CatalogRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final PaymentsClient payments = mock(PaymentsClient.class);
    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(catalog, orders, payments,
                Clock.fixed(Instant.parse("2026-03-02T09:00:00Z"), ZoneOffset.UTC));
        when(catalog.pricesOf(anyCollection())).thenReturn(Map.of(
                "ACME-MUG-01", new BigDecimal("12.50"),
                "ACME-TEE-02", new BigDecimal("24.00")));
    }

    @Test
    void pricesOrderFromCatalogAndCapturesPayment() {
        Order order = service.place(request(new PlaceOrderRequest.Item("ACME-MUG-01", 2),
                new PlaceOrderRequest.Item("ACME-TEE-02", 1)));

        assertThat(order.amountCents()).isEqualTo(4900);
        assertThat(order.status()).isEqualTo(OrderStatus.PAID);

        ArgumentCaptor<PaymentsClient.PaymentRequest> payment = ArgumentCaptor.forClass(PaymentsClient.PaymentRequest.class);
        verify(payments).capture(payment.capture());
        assertThat(payment.getValue().amountCents()).isEqualTo(4900);
        assertThat(payment.getValue().lines()).hasSize(2);
        verify(orders).updateStatus(order.id(), OrderStatus.PAID);
    }

    @Test
    void marksOrderAsFailedWhenPaymentFails() {
        when(payments.capture(any())).thenThrow(
                new DownstreamException("payments", new ResourceAccessException("timeout")));

        assertThatThrownBy(() -> service.place(request(new PlaceOrderRequest.Item("ACME-MUG-01", 1))))
                .isInstanceOf(DownstreamException.class);

        verify(orders).updateStatus(any(), eq(OrderStatus.PAYMENT_FAILED));
    }

    @Test
    void rejectsUnknownSku() {
        assertThatThrownBy(() -> service.place(request(new PlaceOrderRequest.Item("NOPE", 1))))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("NOPE");

        verify(orders, never()).insert(any());
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThatThrownBy(() -> service.place(request(new PlaceOrderRequest.Item("ACME-MUG-01", 0))))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void rejectsEmptyOrder() {
        assertThatThrownBy(() -> service.place(new PlaceOrderRequest("shopper@example.com", List.of())))
                .isInstanceOf(InvalidOrderException.class);
    }

    private static PlaceOrderRequest request(PlaceOrderRequest.Item... items) {
        return new PlaceOrderRequest("shopper@example.com", List.of(items));
    }
}
