package com.acme.billing;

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
public class InvoiceController {

    private static final Logger log = LoggerFactory.getLogger(InvoiceController.class);

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice issue(@RequestBody InvoiceRequest request) {
        return service.issue(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidInvoice(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(InvoiceTotalMismatchException.class)
    public ProblemDetail totalMismatch(InvoiceTotalMismatchException e) {
        log.error("Invoice rejected", kv("order_id", e.getOrderId()), kv("expected_cents", e.getExpectedCents()),
                kv("invoiced_cents", e.getInvoicedCents()), e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(DownstreamException.class)
    public ProblemDetail downstreamError(DownstreamException e) {
        log.error("Downstream call failed", kv("downstream", e.getService()), e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Invoice could not be recorded");
    }
}
