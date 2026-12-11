package com.autoxpress.repository;

import com.autoxpress.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private ProductRepository productRepository;

    @Test
    void saveReturnsNumberOfInsertedRowsAndSendsProductValues() {
        Product product = new Product(
                null,
                2,
                "Brake Pad",
                "Toyota",
                "NEW",
                "Front brake pad"
        );

        when(jdbcTemplate.update(
                anyString(),
                eq(2),
                eq("Brake Pad"),
                eq("Toyota"),
                eq("NEW"),
                eq("Front brake pad")
        )).thenReturn(1);

        int result = productRepository.save(product);

        assertEquals(1, result);
        verify(jdbcTemplate).update(
                anyString(),
                eq(2),
                eq("Brake Pad"),
                eq("Toyota"),
                eq("NEW"),
                eq("Front brake pad")
        );
    }
}
