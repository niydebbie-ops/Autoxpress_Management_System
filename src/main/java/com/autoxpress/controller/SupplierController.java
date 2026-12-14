
package com.autoxpress.controller;

import com.autoxpress.model.Supplier;
import com.autoxpress.repository.SupplierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.springframework.dao.DataAccessException;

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
    public String addSupplier(@RequestBody SupplierRequest request) {
        Supplier supplier = request.toSupplier();
        validate(supplier);
        try {
            supplierRepository.save(supplier);
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Supplier could not be saved: " + exception.getMostSpecificCause().getMessage(), exception);
        }

        return "Supplier added successfully.";
    }

    @PutMapping("/{supplierId}")
    public ResponseEntity<String> updateSupplier(
            @PathVariable int supplierId, @RequestBody SupplierRequest request) {
        Supplier supplier = request.toSupplier();
        supplier.setSupplierId(supplierId);
        validate(supplier);
        try {
            return supplierRepository.update(supplier) == 0
                    ? ResponseEntity.notFound().build()
                    : ResponseEntity.ok("Supplier updated successfully.");
        } catch (DataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Supplier could not be updated: " + exception.getMostSpecificCause().getMessage(), exception);
        }
    }

    @PatchMapping("/{supplierId}/archive")
    public ResponseEntity<String> archiveSupplier(@PathVariable int supplierId) {
        return supplierRepository.archiveById(supplierId) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Supplier archived successfully.");
    }

    private void validate(Supplier supplier) {
        if (supplier.getSupplierName() == null || supplier.getSupplierName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supplier name is required.");
        }
    }

    public record SupplierRequest(String supplierName, String country, String phone,
                                  String email, String address) {
        Supplier toSupplier() {
            Supplier supplier = new Supplier();
            supplier.setSupplierName(trim(supplierName));
            supplier.setCountry(trim(country));
            supplier.setPhone(trim(phone));
            supplier.setEmail(trim(email));
            supplier.setAddress(trim(address));
            return supplier;
        }

        private static String trim(String value) {
            return value == null ? null : value.trim();
        }
    }
}
