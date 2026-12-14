
package com.autoxpress.controller;

import com.autoxpress.model.ImportBatch;
import com.autoxpress.repository.ImportBatchRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;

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

    @PatchMapping("/{batchId}/archive")
    public ResponseEntity<String> archiveBatch(@PathVariable int batchId) {
        return importBatchRepository.archiveById(batchId) == 0 ? ResponseEntity.notFound().build() : ResponseEntity.ok("Import batch archived successfully.");
    }

    // Add a new import batch
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addImportBatch(@RequestBody ImportBatchRequest request) {
        ImportBatch batch = request.toBatch();
        validate(batch);
        try {
            if (importBatchRepository.save(batch) <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Import batch was not saved.");
        }
        catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Import batch could not be saved: " + exception.getMostSpecificCause().getMessage(), exception);
        }

        return "Import batch added successfully.";
    }

    @PutMapping("/{batchId}")
    public String updateImportBatch(@PathVariable int batchId, @RequestBody ImportBatchRequest request) {
        ImportBatch batch = request.toBatch();
        batch.setBatchId(batchId);
        validate(batch);
        if (!importBatchRepository.update(batch)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import batch was not found.");
        return "Import batch updated successfully.";
    }

    private void validate(ImportBatch batch) {
        if (batch.getSupplierId() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid supplier is required.");
        if (batch.getBatchReference() == null || batch.getBatchReference().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Batch reference is required.");
        if (batch.getImportDate() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Import date is required.");
    }

    public record ImportBatchRequest(int supplierId, String batchReference, String importDate, String notes) {
        ImportBatch toBatch() {
            LocalDate date;
            try {
                date = importDate == null || importDate.isBlank() ? null : LocalDate.parse(importDate);
            } catch (DateTimeParseException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Import date must use yyyy-MM-dd.", exception);
            }
            return new ImportBatch(0, supplierId,
                    batchReference == null ? null : batchReference.trim(), date,
                    notes == null ? null : notes.trim());
        }
    }
}
