package com.autoxpress.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductTest {

    @Test
    void constructorStoresProductDetails() {
        Product product = new Product(
                1,
                2,
                "Brake Pad",
                "Toyota",
                "NEW",
                "Front brake pad"
        );

        assertEquals(1, product.getProductId());
        assertEquals(2, product.getCategoryId());
        assertEquals("Brake Pad", product.getProductName());
        assertEquals("Toyota", product.getBrand());
        assertEquals("NEW", product.getConditionStatus());
        assertEquals("Front brake pad", product.getDescription());
    }

    @Test
    void settersUpdateProductDetails() {
        Product product = new Product();

        product.setProductId(10);
        product.setCategoryId(3);
        product.setProductName("Oil Filter");
        product.setBrand("Bosch");
        product.setConditionStatus("USED");
        product.setDescription("Engine oil filter");

        assertEquals(10, product.getProductId());
        assertEquals(3, product.getCategoryId());
        assertEquals("Oil Filter", product.getProductName());
        assertEquals("Bosch", product.getBrand());
        assertEquals("USED", product.getConditionStatus());
        assertEquals("Engine oil filter", product.getDescription());
    }
}
