package com.acme.payments;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = LegacyErpClient.class, properties = "clients.legacy-erp.url=http://erp.test")
class LegacyErpClientTest {

    @Autowired
    private LegacyErpClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void sendsPosting() {
        server.expect(requestTo("http://erp.test/postings"))
                .andExpect(content().json("{\"orderId\":\"order-1\",\"amountCents\":1250}"))
                .andRespond(withStatus(HttpStatus.CREATED));

        client.recordPosting("order-1", 1250);

        server.verify();
    }

    @Test
    void wrapsErpFailures() {
        server.expect(requestTo("http://erp.test/postings")).andRespond(withServerError());

        assertThatThrownBy(() -> client.recordPosting("order-1", 1250)).isInstanceOf(DownstreamException.class);
    }
}
