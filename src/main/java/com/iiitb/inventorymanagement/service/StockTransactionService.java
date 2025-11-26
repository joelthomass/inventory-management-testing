package com.iiitb.inventorymanagement.service;

import com.iiitb.inventorymanagement.dto.StockTransactionDTO;
import com.iiitb.inventorymanagement.exception.InsufficientStockException;
import com.iiitb.inventorymanagement.exception.ResourceNotFoundException;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.model.StockTransaction;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import com.iiitb.inventorymanagement.repository.StockTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockTransactionService {

    private final StockTransactionRepository transactionRepository;
    private final ProductRepository productRepository;

    @Transactional
    public StockTransactionDTO recordTransaction(StockTransactionDTO transactionDTO) {
        log.info("Recording stock transaction for product ID: {}, Type: {}, Quantity: {}",
                transactionDTO.getProductId(), transactionDTO.getType(), transactionDTO.getQuantity());

        // Validate quantity
        if (transactionDTO.getQuantity() == null || transactionDTO.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        // Fetch product
        Product product = productRepository.findById(transactionDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + transactionDTO.getProductId()));

        // Process transaction based on type
        int currentStock = product.getQuantity();
        int newStock;

        switch (transactionDTO.getType()) {
            case STOCK_IN:
            case RETURN:
                newStock = currentStock + transactionDTO.getQuantity();
                break;
            case STOCK_OUT:
            case ADJUSTMENT:
                newStock = currentStock - transactionDTO.getQuantity();
                if (newStock < 0) {
                    throw new InsufficientStockException(
                            "Insufficient stock for product: " + product.getName() +
                                    ". Available: " + currentStock +
                                    ", Requested: " + transactionDTO.getQuantity()
                    );
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid transaction type: " + transactionDTO.getType());
        }

        // Update product stock
        product.setQuantity(newStock);
        productRepository.save(product);

        // Create transaction record
        StockTransaction transaction = StockTransaction.builder()
                .product(product)
                .type(transactionDTO.getType())
                .quantity(transactionDTO.getQuantity())
                .notes(transactionDTO.getNotes())
                .performedBy(transactionDTO.getPerformedBy())
                .transactionDate(LocalDateTime.now())
                .build();

        StockTransaction savedTransaction = transactionRepository.save(transaction);

        log.info("Stock transaction recorded successfully. Transaction ID: {}, New stock level: {}",
                savedTransaction.getId(), newStock);

        return mapToDTO(savedTransaction);
    }

    @Transactional(readOnly = true)
    public StockTransactionDTO getTransactionById(Long id) {
        log.info("Fetching transaction with ID: {}", id);
        StockTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + id));
        return mapToDTO(transaction);
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDTO> getAllTransactions() {
        log.info("Fetching all transactions");
        return transactionRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDTO> getTransactionsByProductId(Long productId) {
        log.info("Fetching transactions for product ID: {}", productId);
        return transactionRepository.findByProductId(productId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDTO> getTransactionsByType(StockTransaction.TransactionType type) {
        log.info("Fetching transactions by type: {}", type);
        return transactionRepository.findByType(type).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDTO> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end) {
        log.info("Fetching transactions between {} and {}", start, end);
        return transactionRepository.findByTransactionDateBetween(start, end).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDTO> getTransactionsByPerformedBy(String performedBy) {
        log.info("Fetching transactions performed by: {}", performedBy);
        return transactionRepository.findByPerformedBy(performedBy).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Helper method for mapping
    private StockTransactionDTO mapToDTO(StockTransaction transaction) {
        return StockTransactionDTO.builder()
                .id(transaction.getId())
                .productId(transaction.getProduct().getId())
                .productName(transaction.getProduct().getName())
                .type(transaction.getType())
                .quantity(transaction.getQuantity())
                .notes(transaction.getNotes())
                .performedBy(transaction.getPerformedBy())
                .build();
    }
}