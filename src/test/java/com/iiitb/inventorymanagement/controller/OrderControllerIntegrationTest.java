package com.iiitb.inventorymanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.inventorymanagement.dto.OrderDTO;
import com.iiitb.inventorymanagement.dto.OrderItemDTO;
import com.iiitb.inventorymanagement.model.Order;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.repository.OrderRepository;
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
import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product testProduct;
    private OrderDTO testOrderDTO;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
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

        OrderItemDTO itemDTO = OrderItemDTO.builder()
                .productId(testProduct.getId())
                .quantity(5)
                .build();

        testOrderDTO = OrderDTO.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(Arrays.asList(itemDTO))
                .build();
    }

    @Test
    void testCreateOrder_Success() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.customerEmail").value("john@example.com"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(250.00))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void testCreateOrder_InvalidEmail_ReturnsBadRequest() throws Exception {
        testOrderDTO.setCustomerEmail("invalid-email");

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateOrder_InsufficientStock_ReturnsBadRequest() throws Exception {
        testProduct.setQuantity(2);
        productRepository.save(testProduct);

        OrderItemDTO itemDTO = OrderItemDTO.builder()
                .productId(testProduct.getId())
                .quantity(10) // More than available
                .build();

        testOrderDTO.setItems(Arrays.asList(itemDTO));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateOrder_ProductNotFound_ReturnsNotFound() throws Exception {
        OrderItemDTO itemDTO = OrderItemDTO.builder()
                .productId(999L) // Non-existent product
                .quantity(5)
                .build();

        testOrderDTO.setItems(Arrays.asList(itemDTO));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetOrderById_Success() throws Exception {
        String orderJson = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andReturn().getResponse().getContentAsString();

        OrderDTO createdOrder = objectMapper.readValue(orderJson, OrderDTO.class);

        mockMvc.perform(get("/api/orders/{id}", createdOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdOrder.getId()))
                .andExpect(jsonPath("$.customerName").value("John Doe"));
    }

    @Test
    void testGetOrderById_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllOrders_Success() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testOrderDTO)));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testGetOrdersByStatus_Success() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testOrderDTO)));

        mockMvc.perform(get("/api/orders/status/{status}", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void testGetOrdersByCustomerEmail_Success() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testOrderDTO)));

        mockMvc.perform(get("/api/orders/customer/{email}", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].customerEmail").value("john@example.com"));
    }

    @Test
    void testUpdateOrderStatus_Success() throws Exception {
        String orderJson = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andReturn().getResponse().getContentAsString();

        OrderDTO createdOrder = objectMapper.readValue(orderJson, OrderDTO.class);

        mockMvc.perform(patch("/api/orders/{id}/status", createdOrder.getId())
                        .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testConfirmOrder_Success() throws Exception {
        String orderJson = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andReturn().getResponse().getContentAsString();

        OrderDTO createdOrder = objectMapper.readValue(orderJson, OrderDTO.class);

        mockMvc.perform(patch("/api/orders/{id}/confirm", createdOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testCancelOrder_Success() throws Exception {
        String orderJson = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testOrderDTO)))
                .andReturn().getResponse().getContentAsString();

        OrderDTO createdOrder = objectMapper.readValue(orderJson, OrderDTO.class);

        mockMvc.perform(patch("/api/orders/{id}/cancel", createdOrder.getId()))
                .andExpect(status().isNoContent());
    }
}