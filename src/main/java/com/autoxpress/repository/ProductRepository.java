
package com.autoxpress.repository;

import com.autoxpress.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Retrieve all products
    public List<Product> findAll() {

        String sql = """
                SELECT product_id,
                       category_id,
                       product_name,
                       brand,
                       condition_status,
                       description
                FROM products
                WHERE is_archived = FALSE
                ORDER BY product_id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Product(
                        rs.getInt("product_id"),
                        rs.getInt("category_id"),
                        rs.getString("product_name"),
                        rs.getString("brand"),
                        rs.getString("condition_status"),
                        rs.getString("description")
                )
        );
    }

    // Insert a new product
    public int save(Product product) {

        String sql = """
                INSERT INTO products
                (category_id, product_name, brand, condition_status, description)
                VALUES (?, ?, ?, ?, ?)
                """;

        try {
            return jdbcTemplate.update(
                    sql,
                    product.getCategoryId(),
                    product.getProductName(),
                    product.getBrand(),
                    product.getConditionStatus(),
                    product.getDescription()
            );

        } catch (Exception e) {
            System.err.println("ERROR WHILE SAVING PRODUCT:");
            e.printStackTrace();
            throw e;
        }
    }

    public int update(Product product) {
        return jdbcTemplate.update("""
                UPDATE products
                SET category_id = ?, product_name = ?, brand = ?,
                    condition_status = ?, description = ?
                WHERE product_id = ?
                """,
                product.getCategoryId(), product.getProductName(),
                product.getBrand(), product.getConditionStatus(),
                product.getDescription(), product.getProductId());
    }

    public int archiveById(int productId) {
        return jdbcTemplate.update(
                "UPDATE products SET is_archived = TRUE WHERE product_id = ? AND is_archived = FALSE",
                productId);
    }
}
