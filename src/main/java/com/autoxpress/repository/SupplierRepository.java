
package com.autoxpress.repository;

import com.autoxpress.model.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SupplierRepository {

    private final JdbcTemplate jdbcTemplate;

    public SupplierRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Retrieve all suppliers
    public List<Supplier> findAll() {

        String sql = """
                SELECT supplier_id, supplier_name, country,
                       phone, email, address
                FROM suppliers
                WHERE is_archived = FALSE
                ORDER BY supplier_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Supplier(
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("country"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                )
        );
    }

    // Save a new supplier
    public int save(Supplier supplier) {

        String sql = """
                INSERT INTO suppliers
                (supplier_name, country, phone, email, address)
                VALUES (?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                supplier.getSupplierName(),
                supplier.getCountry(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress()
        );
    }

    public int update(Supplier supplier) {
        int updated = jdbcTemplate.update("""
                UPDATE suppliers
                SET supplier_name = ?, country = ?, phone = ?,
                    email = ?, address = ?
                WHERE supplier_id = ?
                """,
                supplier.getSupplierName(), supplier.getCountry(),
                supplier.getPhone(), supplier.getEmail(), supplier.getAddress(),
                supplier.getSupplierId());
        if (updated > 0) return updated;
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM suppliers WHERE supplier_id = ? AND is_archived = FALSE",
                Integer.class, supplier.getSupplierId());
    }

    public int archiveById(int supplierId) {
        return jdbcTemplate.update(
                "UPDATE suppliers SET is_archived = TRUE WHERE supplier_id = ? AND is_archived = FALSE",
                supplierId);
    }
}
