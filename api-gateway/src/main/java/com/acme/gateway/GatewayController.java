package com.acme.gateway;

import static net.logstash.logback.argument.StructuredArguments.kv;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

@RestController
@RequestMapping("/api")
public class GatewayController {

    private static final Logger log = LoggerFactory.getLogger(GatewayController.class);
    private static final String BEARER = "Bearer ";

    private final AuthClient authClient;
    private final OrdersClient ordersClient;
    private final InventoryClient inventoryClient;

    public GatewayController(AuthClient authClient, OrdersClient ordersClient, InventoryClient inventoryClient) {
        this.authClient = authClient;
        this.ordersClient = ordersClient;
        this.inventoryClient = inventoryClient;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<String> login(@RequestBody String credentials) {
        return json(HttpStatus.OK, authClient.login(credentials));
    }

    @GetMapping("/inventory")
    public ResponseEntity<String> inventory() {
        return json(HttpStatus.OK, inventoryClient.listProducts());
    }

    @PostMapping("/orders")
    public ResponseEntity<String> placeOrder(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @RequestBody PlaceOrderRequest request) {
        if (authorization == null || !authorization.startsWith(BEARER)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return authClient.subjectOf(authorization.substring(BEARER.length()))
                .map(customer -> json(HttpStatus.CREATED, ordersClient.placeOrder(customer, request.items())))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<String> clientError(HttpClientErrorException e) {
        return ResponseEntity.status(e.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(e.getResponseBodyAsString());
    }

    @ExceptionHandler(DownstreamException.class)
    public ProblemDetail downstreamError(DownstreamException e) {
        log.error("Downstream call failed", kv("downstream", e.getService()), e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Upstream service unavailable");
    }

    private static ResponseEntity<String> json(HttpStatus status, String body) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    public record PlaceOrderRequest(List<OrdersClient.OrderItem> items) {
    }
}
