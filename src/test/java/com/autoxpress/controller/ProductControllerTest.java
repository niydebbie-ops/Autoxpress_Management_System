package com.autoxpress.controller;

import com.autoxpress.model.Product;
import com.autoxpress.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductController productController;

    @Test
    void addProductSavesValidProduct() {
        Product product = new Product(
                null,
                2,
                "Brake Pad",
                "Toyota",
                "NEW",
                "Front brake pad"
        );

        String result = productController.addProduct(product);

        assertEquals("Product added successfully!", result);
        verify(productRepository).save(product);
    }

    @Test
    void addProductRejectsProductWithoutName() {
        Product product = new Product(
                null,
                2,
                "",
                "Toyota",
                "NEW",
                "Front brake pad"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productController.addProduct(product)
        );

        assertEquals("Product name is required.", exception.getMessage());
        verify(productRepository, never()).save(product);
    }
}
