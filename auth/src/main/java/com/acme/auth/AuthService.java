package com.acme.auth;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    static final Duration TOKEN_TTL = Duration.ofHours(1);

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final DemoUserProperties demoUser;
    private final Clock clock;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    @Autowired
    public AuthService(DemoUserProperties demoUser) {
        this(demoUser, Clock.systemUTC());
    }

    AuthService(DemoUserProperties demoUser, Clock clock) {
        this.demoUser = demoUser;
        this.clock = clock;
    }

    public Optional<String> login(String email, String password) {
        if (!matchesDemoUser(email, password)) {
            log.info("Login rejected", kv("reason", "invalid_credentials"));
            return Optional.empty();
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(email, clock.instant().plus(TOKEN_TTL)));
        log.info("Login succeeded");
        return Optional.of(token);
    }

    public Optional<String> subjectOf(String token) {
        if (token == null) {
            return Optional.empty();
        }
        Session session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expiresAt().isBefore(clock.instant())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.subject());
    }

    private boolean matchesDemoUser(String email, String password) {
        String expectedPassword = demoUser.password();
        if (expectedPassword == null || expectedPassword.isEmpty() || email == null || password == null) {
            return false;
        }
        return email.equalsIgnoreCase(demoUser.email())
                && MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                        expectedPassword.getBytes(StandardCharsets.UTF_8));
    }

    private record Session(String subject, Instant expiresAt) {
    }
}
