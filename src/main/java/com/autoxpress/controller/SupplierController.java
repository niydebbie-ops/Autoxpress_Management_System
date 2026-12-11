
package com.autoxpress.controller;

import com.autoxpress.model.Supplier;
import com.autoxpress.repository.SupplierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "*")
public class SupplierController {

    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // Get all suppliers
    @GetMapping
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    // Add a new supplier
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addSupplier(@RequestBody Supplier supplier) {

        if (supplier.getSupplierName() == null ||
                supplier.getSupplierName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }

        supplierRepository.save(supplier);

        return "Supplier added successfully.";
    }

    @PutMapping("/{supplierId}")
    public ResponseEntity<String> updateSupplier(
            @PathVariable int supplierId, @RequestBody Supplier supplier) {
        supplier.setSupplierId(supplierId);
        if (supplier.getSupplierName() == null || supplier.getSupplierName().trim().isEmpty())
            throw new IllegalArgumentException("Supplier name is required.");
        return supplierRepository.update(supplier) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Supplier updated successfully.");
    }

    @PatchMapping("/{supplierId}/archive")
    public ResponseEntity<String> archiveSupplier(@PathVariable int supplierId) {
        return supplierRepository.archiveById(supplierId) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Supplier archived successfully.");
    }
}
