package com.acme.erp;

import java.util.ArrayList;
import java.util.List;

class InMemoryPostingRepository implements PostingRepository {

    private final List<Posting> postings = new ArrayList<>();

    @Override
    public Posting save(String orderId, long amountCents) {
        Posting posting = new Posting(postings.size() + 1, orderId, amountCents);
        postings.add(posting);
        return posting;
    }

    @Override
    public List<Posting> findByOrderId(String orderId) {
        List<Posting> result = new ArrayList<>();
        for (Posting posting : postings) {
            if (posting.getOrderId().equals(orderId)) {
                result.add(posting);
            }
        }
        return result;
    }
}
