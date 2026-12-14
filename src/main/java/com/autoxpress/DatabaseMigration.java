package com.autoxpress;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Applies small backwards-compatible columns to databases created before the
 * role, archive, and sale-attribution features were added. */
@Component
public class DatabaseMigration implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigration.class);
    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        addColumnIfPossible("sales", "recorded_by_user_id", "INT NULL");
        addColumnIfPossible("sales", "amount_paid", "DECIMAL(12, 2) NOT NULL DEFAULT 0");
        try {
            jdbcTemplate.update("""
                    UPDATE sales
                    SET amount_paid = total_amount
                    WHERE payment_type = 'Cash' AND amount_paid = 0
                    """);
        } catch (DataAccessException exception) {
            log.warn("Could not initialize legacy cash payment amounts: {}",
                    exception.getMostSpecificCause().getMessage());
        }
        addColumnIfPossible("customers", "recorded_by_user_id", "INT NULL");
        addColumnIfPossible("products", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("customers", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("suppliers", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("clinic_services", "service_charge_due", "DECIMAL(12, 2) NOT NULL DEFAULT 0");
        addColumnIfPossible("clinic_services", "amount_paid", "DECIMAL(12, 2) NOT NULL DEFAULT 0");
        addColumnIfPossible("import_items", "quantity_used", "INT NOT NULL DEFAULT 0");
        addColumnIfPossible("sales", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("clinic_services", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("import_batches", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfPossible("import_items", "is_archived", "BOOLEAN NOT NULL DEFAULT FALSE");
        try {
            jdbcTemplate.update("UPDATE import_items SET quantity_used = quantity_received - quantity_available WHERE quantity_used = 0 AND quantity_received >= quantity_available");
        } catch (DataAccessException exception) {
            log.warn("Could not initialize imported item used quantities: {}", exception.getMostSpecificCause().getMessage());
        }
        try {
            jdbcTemplate.update("UPDATE clinic_services SET service_charge_due = service_charge WHERE service_charge_due = 0");
        } catch (DataAccessException exception) {
            log.warn("Could not initialize clinic service charge due values: {}",
                    exception.getMostSpecificCause().getMessage());
        }
    }

    private void addColumnIfPossible(String table, String column, String definition) {
        try {
            Integer columnCount = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*)
                    FROM INFORMATION_SCHEMA.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME = ?
                      AND COLUMN_NAME = ?
                    """, Integer.class, table, column);

            if (columnCount != null && columnCount == 0) {
                jdbcTemplate.execute("ALTER TABLE " + table
                        + " ADD COLUMN " + column + " " + definition);
            }
        } catch (DataAccessException exception) {
            // A missing table belongs to the existing database setup and is
            // reported without preventing the application from starting.
            log.warn("Could not verify migration column {}.{}: {}",
                    table, column, exception.getMostSpecificCause().getMessage());
        }
    }
}
