package com.acme.erp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PostingServiceTest {

    private PostingService service;

    @BeforeEach
    void setUp() {
        service = new PostingService(new InMemoryPostingRepository());
    }

    @Test
    void createsPostingForPaidOrder() {
        Posting posting = service.post(request("order-1", 2550));

        assertEquals("order-1", posting.getOrderId());
        assertEquals(2550, posting.getAmountCents());
        assertEquals(1, service.findByOrderId("order-1").size());
    }

    @Test
    void rejectsMissingOrderId() {
        assertThrows(IllegalArgumentException.class, () -> service.post(request(null, 100)));
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> service.post(request("order-1", 0)));
    }

    private static PostingRequest request(String orderId, long amountCents) {
        PostingRequest request = new PostingRequest();
        request.setOrderId(orderId);
        request.setAmountCents(amountCents);
        return request;
    }
}
