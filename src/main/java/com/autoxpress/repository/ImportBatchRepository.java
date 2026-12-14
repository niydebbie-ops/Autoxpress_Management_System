
package com.autoxpress.repository;

import com.autoxpress.model.ImportBatch;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public class ImportBatchRepository {

    private final JdbcTemplate jdbcTemplate;

    public ImportBatchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Retrieve all import batches
    public List<ImportBatch> findAll() {

        String sql = """
                SELECT batch_id, supplier_id, batch_reference,
                       import_date, notes
                FROM import_batches
                WHERE is_archived = FALSE
                ORDER BY batch_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ImportBatch(
                        rs.getInt("batch_id"),
                        rs.getInt("supplier_id"),
                        rs.getString("batch_reference"),
                        rs.getDate("import_date").toLocalDate(),
                        rs.getString("notes")
                )
        );
    }

    public int archiveById(int batchId) {
        return jdbcTemplate.update("UPDATE import_batches SET is_archived = TRUE WHERE batch_id = ? AND is_archived = FALSE", batchId);
    }

    // Save a new import batch
    public int save(ImportBatch batch) {

        String sql = """
                INSERT INTO import_batches
                (supplier_id, batch_reference, import_date, notes)
                VALUES (?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                batch.getSupplierId(),
                batch.getBatchReference(),
                Date.valueOf(batch.getImportDate()),
                batch.getNotes()
        );
    }

    public boolean update(ImportBatch batch) {
        int updated = jdbcTemplate.update("""
                UPDATE import_batches
                SET supplier_id = ?, batch_reference = ?, import_date = ?, notes = ?
                WHERE batch_id = ?
                """, batch.getSupplierId(), batch.getBatchReference(),
                Date.valueOf(batch.getImportDate()), batch.getNotes(), batch.getBatchId());
        return updated > 0 || jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM import_batches WHERE batch_id = ?", Integer.class, batch.getBatchId()) > 0;
    }
}
