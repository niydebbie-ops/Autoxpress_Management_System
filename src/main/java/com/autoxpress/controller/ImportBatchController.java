
package com.autoxpress.controller;

import com.autoxpress.model.ImportBatch;
import com.autoxpress.repository.ImportBatchRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/import-batches")
@CrossOrigin(origins = "*")
public class ImportBatchController {

    private final ImportBatchRepository importBatchRepository;

    public ImportBatchController(ImportBatchRepository importBatchRepository) {
        this.importBatchRepository = importBatchRepository;
    }

    // Get all import batches
    @GetMapping
    public List<ImportBatch> getAllImportBatches() {
        return importBatchRepository.findAll();
    }

    // Add a new import batch
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addImportBatch(@RequestBody ImportBatch batch) {

        if (batch.getSupplierId() <= 0) {
            throw new IllegalArgumentException("A valid supplier is required.");
        }

        if (batch.getBatchReference() == null ||
                batch.getBatchReference().trim().isEmpty()) {
            throw new IllegalArgumentException("Batch reference is required.");
        }

        if (batch.getImportDate() == null) {
            throw new IllegalArgumentException("Import date is required.");
        }

        importBatchRepository.save(batch);

        return "Import batch added successfully.";
    }
}
