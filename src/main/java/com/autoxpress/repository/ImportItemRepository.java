
package com.autoxpress.repository;

import com.autoxpress.model.ImportItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
                       quantity_received, quantity_available, quantity_used,
                       unit_cost, selling_price
                FROM import_items
                WHERE is_archived = FALSE
                ORDER BY import_item_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ImportItem(
                        rs.getInt("import_item_id"),
                        rs.getInt("batch_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity_received"),
                        rs.getInt("quantity_available"),
                        rs.getInt("quantity_used"),
                        rs.getBigDecimal("unit_cost"),
                        rs.getBigDecimal("selling_price")
                )
        );
    }

    public int archiveById(int itemId) {
        return jdbcTemplate.update("UPDATE import_items SET is_archived = TRUE WHERE import_item_id = ? AND is_archived = FALSE", itemId);
    }

    // Save a new imported item
    public int save(ImportItem item) {

        String sql = """
                INSERT INTO import_items
                (batch_id, product_id, quantity_received,
                 quantity_available, quantity_used, unit_cost, selling_price)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                item.getBatchId(),
                item.getProductId(),
                item.getQuantityReceived(),
                item.getQuantityAvailable(),
                item.getQuantityUsed(),
                item.getUnitCost(),
                item.getSellingPrice()
        );
    }

    public boolean update(ImportItem item) {
        int updated = jdbcTemplate.update("""
                UPDATE import_items
                SET batch_id = ?, product_id = ?, quantity_received = ?, quantity_available = ?, quantity_used = ?,
                    unit_cost = ?, selling_price = ?
                WHERE import_item_id = ?
                """, item.getBatchId(), item.getProductId(), item.getQuantityReceived(),
                item.getQuantityAvailable(), item.getQuantityUsed(), item.getUnitCost(), item.getSellingPrice(), item.getImportItemId());
        return updated > 0 || jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM import_items WHERE import_item_id = ?", Integer.class, item.getImportItemId()) > 0;
    }

    public Optional<ImportItem> findById(int itemId) {
        return findAll().stream()
                .filter(item -> item.getImportItemId() == itemId)
                .findFirst();
    }
}

