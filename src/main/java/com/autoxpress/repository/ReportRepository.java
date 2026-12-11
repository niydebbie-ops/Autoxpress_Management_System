
package com.autoxpress.repository;

import com.autoxpress.model.Report;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public class ReportRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Report getSalesReport() {

        String sql = "SELECT COUNT(*) AS total_count, " +
                "COALESCE(SUM(CASE WHEN sale_status = 'Completed' THEN 1 ELSE 0 END), 0) AS completed_count, " +
                "COALESCE(SUM(CASE WHEN sale_status = 'Pending' THEN 1 ELSE 0 END), 0) AS pending_count, " +
                "COALESCE(SUM(CASE WHEN sale_status = 'Completed' THEN total_amount ELSE 0 END), 0) AS total_amount " +
                "FROM sales";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Sales Report",
                        rs.getInt("total_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("pending_count"),
                        rs.getBigDecimal("total_amount")
                ));
    }

    public Report getInventoryReport() {

        String sql = "SELECT COUNT(*) AS total_count, " +
                "COALESCE(SUM(CASE WHEN condition_status = 'Brand New' THEN 1 ELSE 0 END), 0) AS completed_count, " +
                "COALESCE(SUM(CASE WHEN condition_status = 'Used' THEN 1 ELSE 0 END), 0) AS pending_count " +
                "FROM products WHERE is_archived = FALSE";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Inventory Report",
                        rs.getInt("total_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("pending_count"),
                        BigDecimal.ZERO
                ));
    }

    public Report getCustomerReport() {

        String sql = "SELECT COUNT(*) AS total_count, " +
                "COALESCE(SUM(CASE WHEN customer_type = 'Individual' THEN 1 ELSE 0 END), 0) AS completed_count, " +
                "COALESCE(SUM(CASE WHEN customer_type = 'Organization' THEN 1 ELSE 0 END), 0) AS pending_count " +
                "FROM customers WHERE is_archived = FALSE";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Customer Report",
                        rs.getInt("total_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("pending_count"),
                        BigDecimal.ZERO
                ));
    }

    public Report getClinicReport() {

        String sql = "SELECT COUNT(*) AS total_count, " +
                "COALESCE(SUM(CASE WHEN service_status = 'Completed' THEN 1 ELSE 0 END), 0) AS completed_count, " +
                "COALESCE(SUM(CASE WHEN service_status = 'Pending' THEN 1 ELSE 0 END), 0) AS pending_count, " +
                "COALESCE(SUM(service_charge), 0) AS total_amount " +
                "FROM clinic_services";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Tire Clinic Report",
                        rs.getInt("total_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("pending_count"),
                        rs.getBigDecimal("total_amount")
                ));
    }

    public Report getSupplierReport() {

        String sql = "SELECT COUNT(*) AS total_count FROM suppliers WHERE is_archived = FALSE";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Suppliers Report",
                        rs.getInt("total_count"),
                        0,
                        0,
                        BigDecimal.ZERO
                ));
    }

    public Report getImportReport() {

        String sql = "SELECT COUNT(*) AS total_count, " +
                "COALESCE(SUM(quantity_received), 0) AS completed_count, " +
                "COALESCE(SUM(quantity_available), 0) AS pending_count " +
                "FROM import_items";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Report(
                        "Import Report",
                        rs.getInt("total_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("pending_count"),
                        BigDecimal.ZERO
                ));
    }
}
