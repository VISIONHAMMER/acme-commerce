package com.acme.notifications;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = ReportsClient.class, properties = "clients.reports.url=http://reports.test")
class ReportsClientTest {

    @Autowired
    private ReportsClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void recordsEvent() {
        server.expect(requestTo("http://reports.test/events"))
                .andExpect(jsonPath("$.type").value("test.event"))
                .andExpect(jsonPath("$.orderId").value("order-1"))
                .andRespond(withStatus(HttpStatus.ACCEPTED));

        client.record("test.event", "order-1", null);

        server.verify();
    }

    @Test
    void wrapsFailures() {
        server.expect(requestTo("http://reports.test/events")).andRespond(withServerError());

        assertThatThrownBy(() -> client.record("test.event", "order-1", null))
                .isInstanceOf(DownstreamException.class);
    }
}
