package com.acme.notifications;

import org.springframework.web.client.RestClientException;

/**
 * Raised when a downstream service fails or cannot be reached.
 */
public class DownstreamException extends RuntimeException {

    private final String service;

    public DownstreamException(String service, RestClientException cause) {
        super(service + " call failed", cause);
        this.service = service;
    }

    public String getService() {
        return service;
    }
}
