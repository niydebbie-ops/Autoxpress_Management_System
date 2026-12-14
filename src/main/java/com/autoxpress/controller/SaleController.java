
package com.autoxpress.controller;

import com.autoxpress.model.Sale;
import com.autoxpress.repository.SaleRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleRepository saleRepository;

    public SaleController(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    @PatchMapping("/{saleId}/archive")
    public ResponseEntity<String> archiveSale(@PathVariable int saleId) {
        return saleRepository.archiveById(saleId) == 0 ? ResponseEntity.notFound().build() : ResponseEntity.ok("Sale archived successfully.");
    }

    @GetMapping
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @PostMapping
    public Sale createSale(@RequestBody Sale sale, Authentication authentication) {
        if (sale.getSaleDate() == null) {
            sale.setSaleDate(LocalDateTime.now());
        }
        if (sale.getAmountPaid() == null) {
            sale.setAmountPaid("Cash".equalsIgnoreCase(sale.getPaymentType())
                    ? sale.getTotalAmount() : BigDecimal.ZERO);
        }
        if (sale.getSaleStatus() == null || sale.getSaleStatus().isBlank()) {
            sale.setSaleStatus("Completed");
        }
        return saleRepository.save(sale, authentication.getName());
    }

    @PutMapping("/{saleId}")
    public Sale updateSale(@PathVariable int saleId, @RequestBody Sale sale,
                           Authentication authentication) {
        if (sale.getSaleDate() == null || !sale.getSaleDate().toLocalDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only sales dated before today can be edited.");
        }
        if (sale.getAmountPaid() == null) sale.setAmountPaid(BigDecimal.ZERO);
        if (sale.getTotalAmount() == null || sale.getAmountPaid().signum() < 0
                || sale.getAmountPaid().compareTo(sale.getTotalAmount()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount paid must be between zero and the total amount.");
        }
        Sale updated = saleRepository.update(saleId, sale, authentication.getName());
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale not found.");
        }
        return updated;
    }
}
