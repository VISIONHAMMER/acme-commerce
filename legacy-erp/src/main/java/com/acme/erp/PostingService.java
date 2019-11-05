package com.acme.erp;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PostingService {

    private static final Logger LOG = LoggerFactory.getLogger(PostingService.class);

    private final PostingRepository repository;

    public PostingService(PostingRepository repository) {
        this.repository = repository;
    }

    public Posting post(PostingRequest request) {
        if (request.getOrderId() == null || request.getOrderId().isEmpty()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (request.getAmountCents() <= 0) {
            throw new IllegalArgumentException("amountCents must be positive");
        }
        Posting posting = repository.save(request.getOrderId(), request.getAmountCents());
        LOG.info("Ledger posting created");
        return posting;
    }

    public List<Posting> findByOrderId(String orderId) {
        return repository.findByOrderId(orderId);
    }
}
