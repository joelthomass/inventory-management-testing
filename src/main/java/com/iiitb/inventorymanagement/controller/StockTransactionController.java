package com.iiitb.inventorymanagement.controller;

import com.iiitb.inventorymanagement.dto.StockTransactionDTO;
import com.iiitb.inventorymanagement.model.StockTransaction;
import com.iiitb.inventorymanagement.service.StockTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/stock-transactions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StockTransactionController {

    private final StockTransactionService transactionService;

    @PostMapping
    public ResponseEntity<StockTransactionDTO> recordTransaction(
            @Valid @RequestBody StockTransactionDTO transactionDTO) {
        log.info("REST request to record stock transaction for product ID: {}",
                transactionDTO.getProductId());
        StockTransactionDTO transaction = transactionService.recordTransaction(transactionDTO);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockTransactionDTO> getTransactionById(@PathVariable Long id) {
        log.info("REST request to get transaction by ID: {}", id);
        StockTransactionDTO transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping
    public ResponseEntity<List<StockTransactionDTO>> getAllTransactions() {
        log.info("REST request to get all transactions");
        List<StockTransactionDTO> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockTransactionDTO>> getTransactionsByProductId(
            @PathVariable Long productId) {
        log.info("REST request to get transactions for product ID: {}", productId);
        List<StockTransactionDTO> transactions = transactionService.getTransactionsByProductId(productId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<StockTransactionDTO>> getTransactionsByType(
            @PathVariable StockTransaction.TransactionType type) {
        log.info("REST request to get transactions by type: {}", type);
        List<StockTransactionDTO> transactions = transactionService.getTransactionsByType(type);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<StockTransactionDTO>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        log.info("REST request to get transactions between {} and {}", start, end);
        List<StockTransactionDTO> transactions = transactionService.getTransactionsByDateRange(start, end);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/performed-by/{performedBy}")
    public ResponseEntity<List<StockTransactionDTO>> getTransactionsByPerformedBy(
            @PathVariable String performedBy) {
        log.info("REST request to get transactions performed by: {}", performedBy);
        List<StockTransactionDTO> transactions = transactionService.getTransactionsByPerformedBy(performedBy);
        return ResponseEntity.ok(transactions);
    }
}