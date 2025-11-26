package com.iiitb.inventorymanagement.service;

import com.iiitb.inventorymanagement.dto.StockTransactionDTO;
import com.iiitb.inventorymanagement.exception.InsufficientStockException;
import com.iiitb.inventorymanagement.exception.ResourceNotFoundException;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.model.StockTransaction;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import com.iiitb.inventorymanagement.repository.StockTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockTransactionServiceTest {

    @Mock
    private StockTransactionRepository transactionRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private StockTransactionService transactionService;

    private Product testProduct;
    private StockTransaction testTransaction;
    private StockTransactionDTO testTransactionDTO;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .sku("TEST-001")
                .price(new BigDecimal("50.00"))
                .quantity(100)
                .reorderLevel(10)
                .status(Product.ProductStatus.ACTIVE)
                .category("Electronics")
                .build();

        testTransaction = StockTransaction.builder()
                .id(1L)
                .product(testProduct)
                .type(StockTransaction.TransactionType.STOCK_IN)
                .quantity(50)
                .notes("Test transaction")
                .performedBy("admin")
                .transactionDate(LocalDateTime.now())
                .build();

        testTransactionDTO = StockTransactionDTO.builder()
                .productId(1L)
                .type(StockTransaction.TransactionType.STOCK_IN)
                .quantity(50)
                .notes("Test transaction")
                .performedBy("admin")
                .build();
    }

    @Test
    void testRecordTransaction_StockIn_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(transactionRepository.save(any(StockTransaction.class))).thenReturn(testTransaction);

        int initialStock = testProduct.getQuantity();

        // Act
        StockTransactionDTO result = transactionService.recordTransaction(testTransactionDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testTransactionDTO.getProductId(), result.getProductId());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(transactionRepository, times(1)).save(any(StockTransaction.class));
    }

    @Test
    void testRecordTransaction_StockOut_Success() {
        // Arrange
        testTransactionDTO.setType(StockTransaction.TransactionType.STOCK_OUT);
        testTransactionDTO.setQuantity(30);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(transactionRepository.save(any(StockTransaction.class))).thenReturn(testTransaction);

        // Act
        StockTransactionDTO result = transactionService.recordTransaction(testTransactionDTO);

        // Assert
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(transactionRepository, times(1)).save(any(StockTransaction.class));
    }

    @Test
    void testRecordTransaction_StockOut_InsufficientStock_ThrowsException() {
        // Arrange
        testProduct.setQuantity(10);
        testTransactionDTO.setType(StockTransaction.TransactionType.STOCK_OUT);
        testTransactionDTO.setQuantity(50);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(InsufficientStockException.class, () -> {
            transactionService.recordTransaction(testTransactionDTO);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
        verify(transactionRepository, never()).save(any(StockTransaction.class));
    }

    @Test
    void testRecordTransaction_InvalidQuantity_ThrowsException() {
        // Arrange
        testTransactionDTO.setQuantity(0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.recordTransaction(testTransactionDTO);
        });

        verify(transactionRepository, never()).save(any(StockTransaction.class));
    }

    @Test
    void testRecordTransaction_NegativeQuantity_ThrowsException() {
        // Arrange
        testTransactionDTO.setQuantity(-10);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.recordTransaction(testTransactionDTO);
        });

        verify(transactionRepository, never()).save(any(StockTransaction.class));
    }

    @Test
    void testRecordTransaction_ProductNotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        testTransactionDTO.setProductId(999L);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            transactionService.recordTransaction(testTransactionDTO);
        });

        verify(productRepository, times(1)).findById(999L);
        verify(transactionRepository, never()).save(any(StockTransaction.class));
    }

    @Test
    void testGetTransactionById_Success() {
        // Arrange
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        // Act
        StockTransactionDTO result = transactionService.getTransactionById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getId());
        verify(transactionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTransactionById_NotFound_ThrowsException() {
        // Arrange
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            transactionService.getTransactionById(999L);
        });

        verify(transactionRepository, times(1)).findById(999L);
    }

    @Test
    void testGetAllTransactions_Success() {
        // Arrange
        when(transactionRepository.findAll()).thenReturn(Arrays.asList(testTransaction));

        // Act
        List<StockTransactionDTO> results = transactionService.getAllTransactions();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(transactionRepository, times(1)).findAll();
    }

    @Test
    void testGetTransactionsByProductId_Success() {
        // Arrange
        when(transactionRepository.findByProductId(1L)).thenReturn(Arrays.asList(testTransaction));

        // Act
        List<StockTransactionDTO> results = transactionService.getTransactionsByProductId(1L);

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(transactionRepository, times(1)).findByProductId(1L);
    }

    @Test
    void testGetTransactionsByType_Success() {
        // Arrange
        when(transactionRepository.findByType(StockTransaction.TransactionType.STOCK_IN))
                .thenReturn(Arrays.asList(testTransaction));

        // Act
        List<StockTransactionDTO> results = transactionService
                .getTransactionsByType(StockTransaction.TransactionType.STOCK_IN);

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(transactionRepository, times(1)).findByType(StockTransaction.TransactionType.STOCK_IN);
    }
}