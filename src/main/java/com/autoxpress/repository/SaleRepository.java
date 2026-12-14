
package com.autoxpress.repository;

import com.autoxpress.model.Sale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class SaleRepository {

    private final JdbcTemplate jdbcTemplate;

    public SaleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Sale> findAll() {

        String sql = """
                SELECT sale_id,
                       customer_id,
                       sale_date,
                       payment_type,
                       total_amount,
                       amount_paid,
                       sale_status,
                       COALESCE(NULLIF(CONCAT_WS(' ', e.first_name, e.last_name), ''), u.username, 'Unknown') AS recorded_by
                FROM sales s
                LEFT JOIN users u ON s.recorded_by_user_id = u.user_id
                LEFT JOIN employees e ON u.employee_id = e.employee_id
                WHERE s.is_archived = FALSE
                ORDER BY sale_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Sale(
                        rs.getInt("sale_id"),
                        rs.getInt("customer_id"),
                        rs.getTimestamp("sale_date").toLocalDateTime(),
                        rs.getString("payment_type"),
                        rs.getBigDecimal("total_amount"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getString("sale_status"),
                        rs.getString("recorded_by")
                )
        );
    }

    public int archiveById(int saleId) {
        return jdbcTemplate.update("UPDATE sales SET is_archived = TRUE WHERE sale_id = ? AND is_archived = FALSE", saleId);
    }

    public Sale save(Sale sale, String username) {
        Integer userId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM users WHERE username = ?",
                Integer.class, username);

        String sql = """
                INSERT INTO sales
                    (customer_id, sale_date, payment_type, total_amount, amount_paid, sale_status, recorded_by_user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(sql,
                sale.getCustomerId(),
                java.sql.Timestamp.valueOf(sale.getSaleDate()),
                sale.getPaymentType(),
                sale.getTotalAmount(),
                sale.getAmountPaid(),
                Objects.requireNonNullElse(sale.getSaleStatus(), "Completed"),
                userId);

        return jdbcTemplate.queryForObject(
                """
                SELECT s.sale_id, s.customer_id, s.sale_date, s.payment_type,
                       s.total_amount, s.amount_paid, s.sale_status,
                       COALESCE(NULLIF(CONCAT_WS(' ', e.first_name, e.last_name), ''), u.username, 'Unknown') AS recorded_by
                FROM sales s
                LEFT JOIN users u ON s.recorded_by_user_id = u.user_id
                LEFT JOIN employees e ON u.employee_id = e.employee_id
                WHERE s.sale_id = LAST_INSERT_ID()
                """,
                (rs, rowNum) -> new Sale(
                        rs.getInt("sale_id"),
                        rs.getInt("customer_id"),
                        rs.getTimestamp("sale_date").toLocalDateTime(),
                        rs.getString("payment_type"),
                        rs.getBigDecimal("total_amount"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getString("sale_status"),
                        rs.getString("recorded_by")
                )
        );
    }

    public Sale update(int saleId, Sale sale, String username) {
        int changed = jdbcTemplate.update("""
                UPDATE sales SET customer_id = ?, sale_date = ?, payment_type = ?,
                    total_amount = ?, amount_paid = ?, sale_status = ?,
                    recorded_by_user_id = (SELECT user_id FROM users WHERE username = ?)
                WHERE sale_id = ?
                """,
                sale.getCustomerId(), java.sql.Timestamp.valueOf(sale.getSaleDate()),
                sale.getPaymentType(), sale.getTotalAmount(), sale.getAmountPaid(), sale.getSaleStatus(),
                username, saleId);
        if (changed == 0) return null;
        return jdbcTemplate.queryForObject("""
                SELECT s.sale_id, s.customer_id, s.sale_date, s.payment_type,
                       s.total_amount, s.amount_paid, s.sale_status,
                       COALESCE(NULLIF(CONCAT_WS(' ', e.first_name, e.last_name), ''), u.username, 'Unknown') AS recorded_by
                FROM sales s LEFT JOIN users u ON s.recorded_by_user_id = u.user_id
                LEFT JOIN employees e ON u.employee_id = e.employee_id WHERE s.sale_id = ?
                """, (rs, rowNum) -> new Sale(rs.getInt("sale_id"), rs.getInt("customer_id"),
                rs.getTimestamp("sale_date").toLocalDateTime(), rs.getString("payment_type"),
                rs.getBigDecimal("total_amount"), rs.getBigDecimal("amount_paid"),
                rs.getString("sale_status"), rs.getString("recorded_by")), saleId);
    }
}
