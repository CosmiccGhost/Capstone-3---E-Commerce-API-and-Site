package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Test
    void search_shouldIncludeNonFeaturedProducts() {

        // Arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product product = new Product();
        product.setName("Test Vinyl");
        product.setPrice(new BigDecimal("25.00"));
        product.setFeatured(false);

        when(productRepository.findAll()).thenReturn(List.of(product));

        // Act
        List<Product> results = productService.search(null, null, null, null);

        // Assert
        assertEquals(1, results.size());
        assertEquals("Test Vinyl", results.get(0).getName());
    }

    @Test
    void update_shouldUpdateProductStock() {

        // Arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product existingProduct = new Product();
        existingProduct.setProductId(1);
        existingProduct.setName("Test Vinyl");
        existingProduct.setStock(5);

        Product updatedProduct = new Product();
        updatedProduct.setName("Test Vinyl");
        updatedProduct.setStock(20);

        when(productRepository.findById(1))
                .thenReturn(java.util.Optional.of(existingProduct));

        when(productRepository.save(any(Product.class)))
                .thenReturn(existingProduct);

        // Act
        productService.update(1, updatedProduct);

        // Assert
        assertEquals(20, existingProduct.getStock());
    }
}