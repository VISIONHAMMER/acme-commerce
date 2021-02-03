package com.acme.notifications;

import static net.logstash.logback.argument.StructuredArguments.kv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping("/notifications")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void send(@RequestBody NotificationRequest request) {
        service.send(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidNotification(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DownstreamException.class)
    public ProblemDetail downstreamError(DownstreamException e) {
        log.error("Downstream call failed", kv("downstream", e.getService()), e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Notification could not be recorded");
    }
}
