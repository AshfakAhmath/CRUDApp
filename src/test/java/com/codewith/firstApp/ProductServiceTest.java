package com.codewith.firstApp;

import com.codewith.firstApp.model.Product;
import com.codewith.firstApp.repository.ProductRepository;
import com.codewith.firstApp.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product(1L, "Laptop", "A powerful laptop", 999.99, 10);
    }

    @Test
    void createProduct_shouldReturnSavedProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        Product result = productService.createProduct(sampleProduct);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        assertEquals(999.99, result.getPrice());
        verify(productRepository, times(1)).save(sampleProduct);
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {
        Product p2 = new Product(2L, "Mouse", "Wireless mouse", 29.99, 50);
        when(productRepository.findAll()).thenReturn(Arrays.asList(sampleProduct, p2));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getProductById_whenExists_shouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        Optional<Product> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals("Laptop", result.get().getName());
    }

    @Test
    void getProductById_whenNotExists_shouldReturnEmpty() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void updateProduct_whenExists_shouldReturnUpdatedProduct() {
        Product updated = new Product(1L, "Gaming Laptop", "High-end gaming laptop", 1499.99, 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updated);

        Optional<Product> result = productService.updateProduct(1L, updated);

        assertTrue(result.isPresent());
        assertEquals("Gaming Laptop", result.get().getName());
        assertEquals(1499.99, result.get().getPrice());
    }

    @Test
    void updateProduct_whenNotExists_shouldReturnEmpty() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.updateProduct(99L, sampleProduct);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteProduct_whenExists_shouldReturnTrue() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        boolean result = productService.deleteProduct(1L);

        assertTrue(result);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProduct_whenNotExists_shouldReturnFalse() {
        when(productRepository.existsById(99L)).thenReturn(false);

        boolean result = productService.deleteProduct(99L);

        assertFalse(result);
        verify(productRepository, never()).deleteById(any());
    }
}
