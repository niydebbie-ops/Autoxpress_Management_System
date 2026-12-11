
package com.autoxpress.controller;

import com.autoxpress.model.Product;
import com.autoxpress.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Add a new product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addProduct(@RequestBody Product product) {

        if (product.getProductName() == null ||
                product.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (product.getCategoryId() <= 0) {
            throw new IllegalArgumentException("A valid category is required.");
        }

        if (product.getConditionStatus() == null ||
                product.getConditionStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("Product condition is required.");
        }

        productRepository.save(product);

        return "Product added successfully!";
    }

    @PutMapping("/{productId}")
    public ResponseEntity<String> updateProduct(
            @PathVariable int productId, @RequestBody Product product) {
        product.setProductId(productId);
        validateProduct(product);
        return productRepository.update(product) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Product updated successfully.");
    }

    @PatchMapping("/{productId}/archive")
    public ResponseEntity<String> archiveProduct(@PathVariable int productId) {
        return productRepository.archiveById(productId) == 0
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok("Product archived successfully.");
    }

    private void validateProduct(Product product) {
        if (product.getProductName() == null || product.getProductName().trim().isEmpty())
            throw new IllegalArgumentException("Product name is required.");
        if (product.getCategoryId() <= 0)
            throw new IllegalArgumentException("A valid category is required.");
        if (product.getConditionStatus() == null || product.getConditionStatus().trim().isEmpty())
            throw new IllegalArgumentException("Product condition is required.");
    }

    // Test endpoint
    @GetMapping("/test")
    public String test() {
        return "AutoXpress API is working!";
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleUnreadableRequest(
            HttpMessageNotReadableException exception) {
        String cause = exception.getMostSpecificCause() == null
                ? exception.getMessage()
                : exception.getMostSpecificCause().getMessage();
        return ResponseEntity.badRequest().body(
                "Invalid product data: " + cause);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidProduct(
            IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
