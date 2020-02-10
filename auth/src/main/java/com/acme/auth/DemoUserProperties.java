package com.acme.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The single storefront account used in non-production environments.
 * Both values come from the environment; an empty password disables login.
 */
@ConfigurationProperties("auth.demo-user")
public record DemoUserProperties(String email, String password) {
}
