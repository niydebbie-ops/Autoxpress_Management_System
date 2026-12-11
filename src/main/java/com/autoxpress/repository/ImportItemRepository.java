
package com.autoxpress.repository;

import com.autoxpress.model.ImportItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ImportItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public ImportItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Retrieve all imported items
    public List<ImportItem> findAll() {

        String sql = """
                SELECT import_item_id, batch_id, product_id,
                       quantity_received, quantity_available,
                       unit_cost, selling_price
                FROM import_items
                ORDER BY import_item_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ImportItem(
                        rs.getInt("import_item_id"),
                        rs.getInt("batch_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity_received"),
                        rs.getInt("quantity_available"),
                        rs.getBigDecimal("unit_cost"),
                        rs.getBigDecimal("selling_price")
                )
        );
    }

    // Save a new imported item
    public int save(ImportItem item) {

        String sql = """
                INSERT INTO import_items
                (batch_id, product_id, quantity_received,
                 quantity_available, unit_cost, selling_price)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                item.getBatchId(),
                item.getProductId(),
                item.getQuantityReceived(),
                item.getQuantityAvailable(),
                item.getUnitCost(),
                item.getSellingPrice()
        );
    }
}

