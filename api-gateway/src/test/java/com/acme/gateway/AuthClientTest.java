package com.acme.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

@RestClientTest(value = AuthClient.class, properties = "clients.auth.url=http://auth.test")
class AuthClientTest {

    @Autowired
    private AuthClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void returnsSubjectOfActiveToken() {
        server.expect(requestTo("http://auth.test/introspect"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"active\":true,\"subject\":\"shopper@example.com\"}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.subjectOf("token")).contains("shopper@example.com");
    }

    @Test
    void returnsEmptyForInactiveToken() {
        server.expect(requestTo("http://auth.test/introspect"))
                .andRespond(withSuccess("{\"active\":false}", MediaType.APPLICATION_JSON));

        assertThat(client.subjectOf("token")).isEmpty();
    }
}
