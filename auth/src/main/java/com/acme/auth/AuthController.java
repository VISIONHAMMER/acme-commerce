package com.acme.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request.email(), request.password())
                .map(token -> ResponseEntity.ok(new TokenResponse(token, "Bearer")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/introspect")
    public IntrospectionResponse introspect(@RequestBody IntrospectionRequest request) {
        return authService.subjectOf(request.token())
                .map(subject -> new IntrospectionResponse(true, subject))
                .orElseGet(() -> new IntrospectionResponse(false, null));
    }

    public record LoginRequest(String email, String password) {
    }

    public record TokenResponse(String token, String tokenType) {
    }

    public record IntrospectionRequest(String token) {
    }

    public record IntrospectionResponse(boolean active, String subject) {
    }
}
