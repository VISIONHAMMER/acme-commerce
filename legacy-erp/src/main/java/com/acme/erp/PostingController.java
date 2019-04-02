package com.acme.erp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/postings")
public class PostingController {

    private final PostingService service;

    public PostingController(PostingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Posting> create(@RequestBody PostingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.post(request));
    }

    @GetMapping("/{orderId}")
    public List<Posting> byOrder(@PathVariable("orderId") String orderId) {
        return service.findByOrderId(orderId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
