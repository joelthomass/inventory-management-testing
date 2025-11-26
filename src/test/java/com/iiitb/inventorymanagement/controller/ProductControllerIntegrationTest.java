package com.iiitb.inventorymanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.inventorymanagement.dto.ProductDTO;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.repository.ProductRepository;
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
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    private Product testProduct;
    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();

        testProduct = Product.builder()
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
                .name("New Product")
                .sku("NEW-001")
                .description("New Description")
                .price(new BigDecimal("149.99"))
                .quantity(50)
                .reorderLevel(5)
                .status(Product.ProductStatus.ACTIVE)
                .category("Books")
                .build();
    }

    @Test
    void testCreateProduct_Success() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Product"))
                .andExpect(jsonPath("$.sku").value("NEW-001"))
                .andExpect(jsonPath("$.price").value(149.99))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    @Test
    void testCreateProduct_DuplicateSku_ReturnsBadRequest() throws Exception {
        productRepository.save(testProduct);

        testProductDTO.setSku("TEST-001"); // Duplicate SKU

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void testCreateProduct_InvalidData_ReturnsBadRequest() throws Exception {
        testProductDTO.setName(""); // Invalid: empty name

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetProductById_Success() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedProduct.getId()))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.sku").value("TEST-001"));
    }

    @Test
    void testGetProductById_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetProductBySku_Success() throws Exception {
        productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/sku/{sku}", "TEST-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("TEST-001"))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void testGetAllProducts_Success() throws Exception {
        productRepository.save(testProduct);

        Product product2 = Product.builder()
                .name("Product 2")
                .sku("TEST-002")
                .price(new BigDecimal("49.99"))
                .quantity(50)
                .reorderLevel(5)
                .status(Product.ProductStatus.ACTIVE)
                .category("Books")
                .build();
        productRepository.save(product2);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].sku").value("TEST-001"))
                .andExpect(jsonPath("$[1].sku").value("TEST-002"));
    }

    @Test
    void testGetProductsByCategory_Success() throws Exception {
        productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/category/{category}", "Electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category").value("Electronics"));
    }

    @Test
    void testGetActiveProducts_Success() throws Exception {
        productRepository.save(testProduct);

        Product inactiveProduct = Product.builder()
                .name("Inactive Product")
                .sku("INACTIVE-001")
                .price(new BigDecimal("29.99"))
                .quantity(10)
                .reorderLevel(2)
                .status(Product.ProductStatus.INACTIVE)
                .category("Other")
                .build();
        productRepository.save(inactiveProduct);

        mockMvc.perform(get("/api/products/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void testGetProductsNeedingReorder_Success() throws Exception {
        testProduct.setQuantity(5); // Below reorder level of 10
        productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/reorder"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].needsReorder").value(true));
    }

    @Test
    void testSearchProducts_Success() throws Exception {
        productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/search")
                        .param("term", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }

    @Test
    void testUpdateProduct_Success() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        testProductDTO.setName("Updated Product");
        testProductDTO.setSku("TEST-001"); // Keep same SKU

        mockMvc.perform(put("/api/products/{id}", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"));
    }

    @Test
    void testUpdateProduct_NotFound_Returns404() throws Exception {
        mockMvc.perform(put("/api/products/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteProduct_Success() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(delete("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void testUpdateStock_Success() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(patch("/api/products/{id}/stock", savedProduct.getId())
                        .param("quantity", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(200));
    }

    @Test
    void testAdjustStock_Addition_Success() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(patch("/api/products/{id}/adjust-stock", savedProduct.getId())
                        .param("adjustment", "50")
                        .param("isAddition", "true"))
                .andExpect(status().isOk());
    }

    @Test
    void testAdjustStock_Subtraction_InsufficientStock_ReturnsBadRequest() throws Exception {
        testProduct.setQuantity(10);
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(patch("/api/products/{id}/adjust-stock", savedProduct.getId())
                        .param("adjustment", "50")
                        .param("isAddition", "false"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsStockAvailable_Sufficient_ReturnsTrue() throws Exception {
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/{id}/stock-available", savedProduct.getId())
                        .param("quantity", "50"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsStockAvailable_Insufficient_ReturnsFalse() throws Exception {
        testProduct.setQuantity(10);
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/{id}/stock-available", savedProduct.getId())
                        .param("quantity", "50"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testNeedsReorder_BelowThreshold_ReturnsTrue() throws Exception {
        testProduct.setQuantity(5); // Below reorder level of 10
        Product savedProduct = productRepository.save(testProduct);

        mockMvc.perform(get("/api/products/{id}/needs-reorder", savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}