package com.iiitb.inventorymanagement.service;

import com.iiitb.inventorymanagement.dto.ProductDTO;
import com.iiitb.inventorymanagement.exception.DuplicateResourceException;
import com.iiitb.inventorymanagement.exception.ResourceNotFoundException;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .sku("TEST-001")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .quantity(100)
                .reorderLevel(10)
                .status(Product.ProductStatus.ACTIVE)
                .category("Electronics")
                .build();

        testProductDTO = ProductDTO.builder()
                .name("Test Product")
                .sku("TEST-001")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .quantity(100)
                .reorderLevel(10)
                .status(Product.ProductStatus.ACTIVE)
                .category("Electronics")
                .build();
    }

    @Test
    void testCreateProduct_Success() {
        // Arrange
        when(productRepository.existsBySku(testProductDTO.getSku())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductDTO result = productService.createProduct(testProductDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testProductDTO.getName(), result.getName());
        assertEquals(testProductDTO.getSku(), result.getSku());
        verify(productRepository, times(1)).existsBySku(testProductDTO.getSku());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProduct_DuplicateSku_ThrowsException() {
        // Arrange
        when(productRepository.existsBySku(testProductDTO.getSku())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            productService.createProduct(testProductDTO);
        });

        verify(productRepository, times(1)).existsBySku(testProductDTO.getSku());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_InvalidSku_ThrowsException() {
        // Arrange
        testProductDTO.setSku("AB"); // Too short

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProductDTO);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_InvalidPrice_ThrowsException() {
        // Arrange
        testProductDTO.setPrice(BigDecimal.ZERO);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProductDTO);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_NegativeQuantity_ThrowsException() {
        // Arrange
        testProductDTO.setQuantity(-5);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProductDTO);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetProductById_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        ProductDTO result = productService.getProductById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testProduct.getId(), result.getId());
        assertEquals(testProduct.getName(), result.getName());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProductById_NotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getProductById(999L);
        });

        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void testGetProductBySku_Success() {
        // Arrange
        when(productRepository.findBySku("TEST-001")).thenReturn(Optional.of(testProduct));

        // Act
        ProductDTO result = productService.getProductBySku("TEST-001");

        // Assert
        assertNotNull(result);
        assertEquals(testProduct.getSku(), result.getSku());
        verify(productRepository, times(1)).findBySku("TEST-001");
    }

    @Test
    void testGetAllProducts_Success() {
        // Arrange
        Product product2 = Product.builder()
                .id(2L)
                .name("Product 2")
                .sku("TEST-002")
                .price(new BigDecimal("49.99"))
                .quantity(50)
                .reorderLevel(5)
                .status(Product.ProductStatus.ACTIVE)
                .category("Books")
                .build();

        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct, product2));

        // Act
        List<ProductDTO> results = productService.getAllProducts();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetProductsByCategory_Success() {
        // Arrange
        when(productRepository.findByCategory("Electronics")).thenReturn(Arrays.asList(testProduct));

        // Act
        List<ProductDTO> results = productService.getProductsByCategory("Electronics");

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Electronics", results.get(0).getCategory());
        verify(productRepository, times(1)).findByCategory("Electronics");
    }

    @Test
    void testGetActiveProducts_Success() {
        // Arrange
        when(productRepository.findByStatus(Product.ProductStatus.ACTIVE))
                .thenReturn(Arrays.asList(testProduct));

        // Act
        List<ProductDTO> results = productService.getActiveProducts();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(Product.ProductStatus.ACTIVE, results.get(0).getStatus());
        verify(productRepository, times(1)).findByStatus(Product.ProductStatus.ACTIVE);
    }

    @Test
    void testGetProductsNeedingReorder_Success() {
        // Arrange
        testProduct.setQuantity(5); // Below reorder level of 10
        when(productRepository.findProductsNeedingReorder()).thenReturn(Arrays.asList(testProduct));

        // Act
        List<ProductDTO> results = productService.getProductsNeedingReorder();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertTrue(results.get(0).getNeedsReorder());
        verify(productRepository, times(1)).findProductsNeedingReorder();
    }

    @Test
    void testUpdateProduct_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        testProductDTO.setName("Updated Product");
        testProductDTO.setPrice(new BigDecimal("149.99"));

        // Act
        ProductDTO result = productService.updateProduct(1L, testProductDTO);

        // Assert
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_NotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.updateProduct(999L, testProductDTO);
        });

        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_ChangingSku_DuplicateSku_ThrowsException() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        testProductDTO.setSku("NEW-SKU");
        when(productRepository.existsBySku("NEW-SKU")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            productService.updateProduct(1L, testProductDTO);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testDeleteProduct_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        productService.deleteProduct(1L);

        // Assert
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateStock_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductDTO result = productService.updateStock(1L, 200);

        // Assert
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateStock_NegativeQuantity_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.updateStock(1L, -10);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testAdjustStock_Addition_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductDTO result = productService.adjustStock(1L, 50, true);

        // Assert
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testAdjustStock_Subtraction_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        ProductDTO result = productService.adjustStock(1L, 30, false);

        // Assert
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testAdjustStock_InsufficientStock_ThrowsException() {
        // Arrange
        testProduct.setQuantity(10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.adjustStock(1L, 50, false);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testIsStockAvailable_Sufficient_ReturnsTrue() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        boolean result = productService.isStockAvailable(1L, 50);

        // Assert
        assertTrue(result);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testIsStockAvailable_Insufficient_ReturnsFalse() {
        // Arrange
        testProduct.setQuantity(10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        boolean result = productService.isStockAvailable(1L, 50);

        // Assert
        assertFalse(result);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testIsStockAvailable_InactiveProduct_ReturnsFalse() {
        // Arrange
        testProduct.setStatus(Product.ProductStatus.INACTIVE);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        boolean result = productService.isStockAvailable(1L, 50);

        // Assert
        assertFalse(result);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testNeedsReorder_BelowThreshold_ReturnsTrue() {
        // Arrange
        testProduct.setQuantity(5); // Below reorder level of 10
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        boolean result = productService.needsReorder(1L);

        // Assert
        assertTrue(result);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testNeedsReorder_AboveThreshold_ReturnsFalse() {
        // Arrange
        testProduct.setQuantity(50); // Above reorder level of 10
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        boolean result = productService.needsReorder(1L);

        // Assert
        assertFalse(result);
        verify(productRepository, times(1)).findById(1L);
    }
}