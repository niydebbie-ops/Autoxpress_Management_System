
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
}
