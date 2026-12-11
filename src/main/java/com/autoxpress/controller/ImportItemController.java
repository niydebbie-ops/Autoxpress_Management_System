
package com.autoxpress.controller;

import com.autoxpress.model.ImportItem;
import com.autoxpress.repository.ImportItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/import-items")
@CrossOrigin(origins = "*")
public class ImportItemController {

    private final ImportItemRepository importItemRepository;

    public ImportItemController(ImportItemRepository importItemRepository) {
        this.importItemRepository = importItemRepository;
    }

    // Get all imported items
    @GetMapping
    public List<ImportItem> getAllImportItems() {
        return importItemRepository.findAll();
    }

    // Add a new imported item
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addImportItem(@RequestBody ImportItem item) {

        if (item.getBatchId() <= 0) {
            throw new IllegalArgumentException("A valid import batch is required.");
        }

        if (item.getProductId() <= 0) {
            throw new IllegalArgumentException("A valid product is required.");
        }

        if (item.getQuantityReceived() <= 0) {
            throw new IllegalArgumentException("Quantity received must be greater than zero.");
        }

        if (item.getQuantityAvailable() < 0 ||
                item.getQuantityAvailable() > item.getQuantityReceived()) {
            throw new IllegalArgumentException("Available quantity must be between zero and quantity received.");
        }

        if (item.getUnitCost() == null ||
                item.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit cost cannot be negative.");
        }

        if (item.getSellingPrice() == null ||
                item.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Selling price cannot be negative.");
        }

        importItemRepository.save(item);

        return "Import item added successfully.";
    }
}
