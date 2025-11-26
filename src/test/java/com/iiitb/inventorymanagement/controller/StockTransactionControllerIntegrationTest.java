package com.iiitb.inventorymanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.inventorymanagement.dto.StockTransactionDTO;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.model.StockTransaction;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import com.iiitb.inventorymanagement.repository.StockTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StockTransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StockTransactionRepository transactionRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product testProduct;
    private StockTransactionDTO testTransactionDTO;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        productRepository.deleteAll();

        testProduct = Product.builder()
                .name("Test Product")
                .sku("TEST-001")
                .price(new BigDecimal("50.00"))
                .quantity(100)
                .reorderLevel(10)
                .status(Product.ProductStatus.ACTIVE)
                .category("Electronics")
                .build();
        testProduct = productRepository.save(testProduct);

        testTransactionDTO = StockTransactionDTO.builder()
                .productId(testProduct.getId())
                .type(StockTransaction.TransactionType.STOCK_IN)
                .quantity(50)
                .notes("Test transaction")
                .performedBy("admin")
                .build();
    }

    @Test
    void testRecordTransaction_StockIn_Success() throws Exception {
        mockMvc.perform(post("/api/stock-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTransactionDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(testProduct.getId()))
                .andExpect(jsonPath("$.type").value("STOCK_IN"))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    @Test
    void testRecordTransaction_StockOut_Success() throws Exception {
        testTransactionDTO.setType(StockTransaction.TransactionType.STOCK_OUT);
        testTransactionDTO.setQuantity(30);

        mockMvc.perform(post("/api/stock-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTransactionDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("STOCK_OUT"));
    }

    @Test
    void testRecordTransaction_InsufficientStock_ReturnsBadRequest() throws Exception {
        testProduct.setQuantity(10);
        productRepository.save(testProduct);

        testTransactionDTO.setType(StockTransaction.TransactionType.STOCK_OUT);
        testTransactionDTO.setQuantity(50);

        mockMvc.perform(post("/api/stock-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTransactionDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRecordTransaction_ProductNotFound_ReturnsNotFound() throws Exception {
        testTransactionDTO.setProductId(999L);

        mockMvc.perform(post("/api/stock-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testTransactionDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllTransactions_Success() throws Exception {
        mockMvc.perform(post("/api/stock-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTransactionDTO)));

        mockMvc.perform(get("/api/stock-transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testGetTransactionsByProductId_Success() throws Exception {
        mockMvc.perform(post("/api/stock-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTransactionDTO)));

        mockMvc.perform(get("/api/stock-transactions/product/{productId}", testProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].productId").value(testProduct.getId()));
    }

    @Test
    void testGetTransactionsByType_Success() throws Exception {
        mockMvc.perform(post("/api/stock-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTransactionDTO)));

        mockMvc.perform(get("/api/stock-transactions/type/{type}", "STOCK_IN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].type").value("STOCK_IN"));
    }
}