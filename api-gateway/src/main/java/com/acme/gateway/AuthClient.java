package com.acme.gateway;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(RestClient.Builder builder, @Value("${clients.auth.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * Forwards the credentials to the auth service. Returns the token response body.
     */
    public String login(String credentialsJson) {
        try {
            return restClient.post()
                    .uri("/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(credentialsJson)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException e) {
            throw e;
        } catch (RestClientException e) {
            throw new DownstreamException("auth", e);
        }
    }

    /**
     * Returns the subject of an active token, or empty when the token is unknown.
     */
    public Optional<String> subjectOf(String token) {
        try {
            Introspection result = restClient.post()
                    .uri("/introspect")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new IntrospectionRequest(token))
                    .retrieve()
                    .body(Introspection.class);
            return result != null && result.active() ? Optional.ofNullable(result.subject()) : Optional.empty();
        } catch (RestClientException e) {
            throw new DownstreamException("auth", e);
        }
    }

    record IntrospectionRequest(String token) {
    }

    record Introspection(boolean active, String subject) {
    }
}
