
package com.autoxpress.repository;

import com.autoxpress.model.ClinicService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClinicServiceRepository {

    private final JdbcTemplate jdbcTemplate;

    public ClinicServiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ClinicService> findAll() {

        String sql = """
                SELECT service_id,
                       customer_id,
                       employee_id,
                       vehicle_registration,
                       tire_description,
                       service_description,
                       service_date,
                       service_charge,
                       amount_paid,
                       COALESCE(service_charge_due, service_charge) AS service_charge_due,
                       service_status
                FROM clinic_services
                WHERE is_archived = FALSE
                ORDER BY service_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ClinicService(
                        rs.getInt("service_id"),
                        rs.getInt("customer_id"),
                        (Integer) rs.getObject("employee_id"),
                        rs.getString("vehicle_registration"),
                        rs.getString("tire_description"),
                        rs.getString("service_description"),
                        rs.getTimestamp("service_date").toLocalDateTime(),
                        rs.getBigDecimal("service_charge"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getBigDecimal("service_charge_due"),
                        rs.getString("service_status")
                )
        );
    }

    public int archiveById(int serviceId) {
        return jdbcTemplate.update("UPDATE clinic_services SET is_archived = TRUE WHERE service_id = ? AND is_archived = FALSE", serviceId);
    }

    public boolean update(int serviceId, ClinicService service) {
        int updated = jdbcTemplate.update("""
                UPDATE clinic_services
                SET customer_id = ?, vehicle_registration = ?, tire_description = ?,
                    service_description = ?, service_date = ?, service_charge = ?, amount_paid = ?, service_charge_due = ?, service_status = ?
                WHERE service_id = ?
                """,
                service.getCustomerId(), service.getVehicleRegistration(), service.getTireDescription(),
                service.getServiceDescription(), java.sql.Timestamp.valueOf(service.getServiceDate()),
                service.getServiceCharge(), service.getAmountPaid(), service.getServiceChargeDue(), service.getServiceStatus(), serviceId);
        return updated > 0 || Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) > 0 FROM clinic_services WHERE service_id = ?",
                Boolean.class, serviceId));
    }

    public int save(ClinicService service, String username) {
        return jdbcTemplate.update("""
                INSERT INTO clinic_services
                (customer_id, employee_id, vehicle_registration, tire_description,
                 service_description, service_date, service_charge, amount_paid, service_charge_due, service_status)
                VALUES (?, (SELECT employee_id FROM users WHERE username = ?), ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                service.getCustomerId(), username, service.getVehicleRegistration(),
                service.getTireDescription(), service.getServiceDescription(),
                java.sql.Timestamp.valueOf(service.getServiceDate()),
                service.getServiceCharge(), service.getAmountPaid(), service.getServiceChargeDue(), service.getServiceStatus());
    }
}
