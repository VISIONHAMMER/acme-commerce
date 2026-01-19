package com.acme.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = PaymentsClient.class, properties = "clients.payments.url=http://payments.test")
class PaymentsClientTest {

    private static final PaymentsClient.PaymentRequest REQUEST = new PaymentsClient.PaymentRequest("order-1", 1250,
            "shopper@example.com", List.of(new PaymentsClient.Line("ACME-MUG-01", new BigDecimal("12.50"), 1)));

    @Autowired
    private PaymentsClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void capturesPayment() {
        server.expect(requestTo("http://payments.test/payments"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"paymentId\":\"p-1\",\"status\":\"CAPTURED\",\"invoiceNumber\":\"INV-1\"}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.capture(REQUEST).status()).isEqualTo("CAPTURED");
    }

    @Test
    void wrapsServerErrors() {
        server.expect(requestTo("http://payments.test/payments")).andRespond(withServerError());

        assertThatThrownBy(() -> client.capture(REQUEST))
                .isInstanceOf(DownstreamException.class)
                .hasMessage("payments call failed");
    }
}
