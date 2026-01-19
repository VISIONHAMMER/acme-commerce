package com.acme.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = BillingClient.class, properties = "clients.billing.url=http://billing.test")
class BillingClientTest {

    @Autowired
    private BillingClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void issuesInvoice() {
        server.expect(requestTo("http://billing.test/invoices"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"invoiceNumber\":\"INV-000007\",\"totalCents\":1250}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.issueInvoice("order-1", 1250, List.of()).invoiceNumber()).isEqualTo("INV-000007");
    }
}
