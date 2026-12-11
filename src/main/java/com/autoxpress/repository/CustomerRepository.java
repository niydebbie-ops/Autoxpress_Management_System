
package com.autoxpress.repository;

import com.autoxpress.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Customer> findAll() {

        String sql = """
                SELECT c.customer_id,
                       c.customer_name,
                       c.customer_type,
                       c.phone,
                       c.email,
                       c.address,
                       COALESCE(NULLIF(CONCAT_WS(' ', e.first_name, e.last_name), ''), u.username, 'Unknown') AS recorded_by
                FROM customers c
                LEFT JOIN users u ON c.recorded_by_user_id = u.user_id
                LEFT JOIN employees e ON u.employee_id = e.employee_id
                WHERE c.is_archived = FALSE
                ORDER BY c.customer_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("customer_type"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("recorded_by")
                )
        );
    }

    public int save(Customer customer, String username) {
        Integer userId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM users WHERE username = ?",
                Integer.class, username);

        String sql = """
                INSERT INTO customers
                (customer_name, customer_type, phone, email, address, recorded_by_user_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                customer.getCustomerName(),
                customer.getCustomerType(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress(),
                userId
        );
    }

    public int update(Customer customer, String username) {
        return jdbcTemplate.update("""
                UPDATE customers
                SET customer_name = ?, customer_type = ?, phone = ?,
                    email = ?, address = ?,
                    recorded_by_user_id = (SELECT user_id FROM users WHERE username = ?)
                WHERE customer_id = ?
                """,
                customer.getCustomerName(), customer.getCustomerType(),
                customer.getPhone(), customer.getEmail(), customer.getAddress(), username,
                customer.getCustomerId());
    }

    public int archiveById(int customerId) {
        return jdbcTemplate.update(
                "UPDATE customers SET is_archived = TRUE WHERE customer_id = ? AND is_archived = FALSE",
                customerId);
    }
}
