
package com.autoxpress.controller;

import com.autoxpress.model.ImportItem;
import com.autoxpress.repository.ImportItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;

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

    @PatchMapping("/{itemId}/archive")
    public ResponseEntity<String> archiveItem(@PathVariable int itemId) {
        return importItemRepository.archiveById(itemId) == 0 ? ResponseEntity.notFound().build() : ResponseEntity.ok("Imported product archived successfully.");
    }

    // Add a new imported item
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addImportItem(@RequestBody ImportItemRequest request) {
        ImportItem item = request.toItem();

        validate(item);
        try { importItemRepository.save(item); }
        catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Imported product could not be saved: " + exception.getMostSpecificCause().getMessage(), exception);
        }

        return "Import item added successfully.";
    }

    @PutMapping("/{itemId}")
    public String updateImportItem(@PathVariable int itemId, @RequestBody ImportItemRequest request) {
        ImportItem item = request.toItem();
        item.setImportItemId(itemId);
        importItemRepository.findById(itemId).ifPresent(existing -> {
            if (item.getBatchId() <= 0) item.setBatchId(existing.getBatchId());
            if (item.getProductId() <= 0) item.setProductId(existing.getProductId());
            if (item.getQuantityReceived() <= 0) item.setQuantityReceived(existing.getQuantityReceived());
            if (item.getQuantityAvailable() < 0) item.setQuantityAvailable(existing.getQuantityAvailable());
            if (item.getQuantityUsed() == 0 && existing.getQuantityUsed() > 0) item.setQuantityUsed(existing.getQuantityUsed());
            if (item.getUnitCost() == null) item.setUnitCost(existing.getUnitCost());
            if (item.getSellingPrice() == null) item.setSellingPrice(existing.getSellingPrice());
        });
        validate(item);
        if (!importItemRepository.update(item)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imported product was not found.");
        return "Imported product updated successfully.";
    }

    private void validate(ImportItem item) {
        if (item.getBatchId() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid import batch is required.");
        if (item.getProductId() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid product is required.");
        if (item.getQuantityReceived() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity received must be greater than zero.");
        if (item.getQuantityUsed() == 0 && item.getQuantityAvailable() < item.getQuantityReceived()) {
            item.setQuantityUsed(item.getQuantityReceived() - item.getQuantityAvailable());
        }
        if (item.getQuantityUsed() < 0 || item.getQuantityUsed() > item.getQuantityReceived()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity used cannot exceed quantity received.");
        item.setQuantityAvailable(item.getQuantityReceived() - item.getQuantityUsed());
        if (item.getQuantityAvailable() < 0 || item.getQuantityAvailable() > item.getQuantityReceived()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Available quantity cannot exceed quantity received.");
        if (item.getUnitCost() == null) item.setUnitCost(BigDecimal.ZERO);
        if (item.getSellingPrice() == null) item.setSellingPrice(BigDecimal.ZERO);
        if (item.getUnitCost().compareTo(BigDecimal.ZERO) < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unit cost cannot be negative.");
        if (item.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selling price cannot be negative.");
    }

    public record ImportItemRequest(Integer batchId, Integer productId, Integer quantityReceived,
                                    Integer quantityAvailable, Integer quantityUsed,
                                    BigDecimal unitCost, BigDecimal sellingPrice) {
        ImportItem toItem() {
            ImportItem item = new ImportItem();
            item.setBatchId(batchId == null ? 0 : batchId);
            item.setProductId(productId == null ? 0 : productId);
            item.setQuantityReceived(quantityReceived == null ? 0 : quantityReceived);
            item.setQuantityAvailable(quantityAvailable == null ? 0 : quantityAvailable);
            item.setQuantityUsed(quantityUsed == null ? 0 : quantityUsed);
            item.setUnitCost(unitCost);
            item.setSellingPrice(sellingPrice);
            return item;
        }
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleImportItemError(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleMalformedImportItem(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body("Imported product data is incomplete or invalid. Check batch, product, quantities and prices.");
    }
}
