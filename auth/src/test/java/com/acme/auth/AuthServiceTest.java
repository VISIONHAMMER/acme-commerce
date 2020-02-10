package com.acme.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private static final DemoUserProperties USER = new DemoUserProperties("shopper@example.com", "test-password");

    @Test
    void issuesTokenForValidCredentials() {
        AuthService service = new AuthService(USER);

        String token = service.login("shopper@example.com", "test-password").orElseThrow();

        assertThat(service.subjectOf(token)).contains("shopper@example.com");
    }

    @Test
    void rejectsWrongPassword() {
        assertThat(new AuthService(USER).login("shopper@example.com", "nope")).isEmpty();
    }

    @Test
    void rejectsEveryoneWhenNoPasswordIsConfigured() {
        AuthService service = new AuthService(new DemoUserProperties("shopper@example.com", ""));

        assertThat(service.login("shopper@example.com", "")).isEmpty();
    }

    @Test
    void expiresTokensAfterTheirTtl() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T10:00:00Z"));
        AuthService service = new AuthService(USER, clock);
        String token = service.login("shopper@example.com", "test-password").orElseThrow();

        clock.now = clock.now.plus(AuthService.TOKEN_TTL).plusSeconds(1);

        assertThat(service.subjectOf(token)).isEmpty();
    }

    @Test
    void unknownTokenHasNoSubject() {
        assertThat(new AuthService(USER).subjectOf("unknown")).isEmpty();
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
