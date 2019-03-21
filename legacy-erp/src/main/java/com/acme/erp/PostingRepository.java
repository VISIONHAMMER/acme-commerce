package com.acme.erp;

import java.util.List;

public interface PostingRepository {

    Posting save(String orderId, long amountCents);

    List<Posting> findByOrderId(String orderId);
}
