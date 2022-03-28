package com.acme.payments;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = NotificationsClient.class, properties = "clients.notifications.url=http://notifications.test")
class NotificationsClientTest {

    @Autowired
    private NotificationsClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void sendsReceiptNotification() {
        server.expect(requestTo("http://notifications.test/notifications"))
                .andExpect(jsonPath("$.template").value("payment.receipt"))
                .andExpect(jsonPath("$.recipient").value("shopper@example.com"))
                .andRespond(withStatus(HttpStatus.ACCEPTED));

        client.sendReceipt("order-1", "shopper@example.com", "receipt");

        server.verify();
    }
}
