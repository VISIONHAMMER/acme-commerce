package com.acme.erp;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcPostingRepository implements PostingRepository {

    private static final RowMapper<Posting> ROW_MAPPER = (rs, rowNum) -> new Posting(
            rs.getLong("id"), rs.getString("order_id"), rs.getLong("amount_cents"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcPostingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Posting save(String orderId, long amountCents) {
        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO erp_postings (order_id, amount_cents) VALUES (?, ?) RETURNING id",
                Long.class, orderId, amountCents);
        return new Posting(id, orderId, amountCents);
    }

    @Override
    public List<Posting> findByOrderId(String orderId) {
        return jdbcTemplate.query(
                "SELECT id, order_id, amount_cents FROM erp_postings WHERE order_id = ? ORDER BY id",
                ROW_MAPPER, orderId);
    }
}
