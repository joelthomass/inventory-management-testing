package com.iiitb.inventorymanagement.service;

import com.iiitb.inventorymanagement.dto.OrderDTO;
import com.iiitb.inventorymanagement.dto.OrderItemDTO;
import com.iiitb.inventorymanagement.exception.InsufficientStockException;
import com.iiitb.inventorymanagement.exception.ResourceNotFoundException;
import com.iiitb.inventorymanagement.model.Order;
import com.iiitb.inventorymanagement.model.OrderItem;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.repository.OrderRepository;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Product testProduct;
    private Order testOrder;
    private OrderDTO testOrderDTO;
    private OrderItemDTO testOrderItemDTO;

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

        testOrderItemDTO = OrderItemDTO.builder()
                .productId(1L)
                .quantity(5)
                .build();

        testOrderDTO = OrderDTO.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(Arrays.asList(testOrderItemDTO))
                .build();

        OrderItem orderItem = OrderItem.builder()
                .id(1L)
                .product(testProduct)
                .quantity(5)
                .unitPrice(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("250.00"))
                .build();

        testOrder = Order.builder()
                .id(1L)
                .orderNumber("ORD-20251125120000-1234")
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(new ArrayList<>(Arrays.asList(orderItem)))
                .totalAmount(new BigDecimal("250.00"))
                .status(Order.OrderStatus.PENDING)
                .build();

        orderItem.setOrder(testOrder);
    }

    @Test
    void testCreateOrder_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        OrderDTO result = orderService.createOrder(testOrderDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testOrderDTO.getCustomerName(), result.getCustomerName());
        assertEquals(testOrderDTO.getCustomerEmail(), result.getCustomerEmail());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCreateOrder_InvalidEmail_ThrowsException() {
        // Arrange
        testOrderDTO.setCustomerEmail("invalid-email");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(testOrderDTO);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_EmptyItems_ThrowsException() {
        // Arrange
        testOrderDTO.setItems(new ArrayList<>());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(testOrderDTO);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_ProductNotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.createOrder(testOrderDTO);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_InsufficientStock_ThrowsException() {
        // Arrange
        testProduct.setQuantity(2); // Less than ordered quantity of 5
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(InsufficientStockException.class, () -> {
            orderService.createOrder(testOrderDTO);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCreateOrder_InactiveProduct_ThrowsException() {
        // Arrange
        testProduct.setStatus(Product.ProductStatus.INACTIVE);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(testOrderDTO);
        });

        verify(productRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testGetOrderById_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // Act
        OrderDTO result = orderService.getOrderById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testOrder.getId(), result.getId());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testGetOrderById_NotFound_ThrowsException() {
        // Arrange
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.getOrderById(999L);
        });

        verify(orderRepository, times(1)).findById(999L);
    }

    @Test
    void testGetOrderByOrderNumber_Success() {
        // Arrange
        when(orderRepository.findByOrderNumber("ORD-20251125120000-1234"))
                .thenReturn(Optional.of(testOrder));

        // Act
        OrderDTO result = orderService.getOrderByOrderNumber("ORD-20251125120000-1234");

        // Assert
        assertNotNull(result);
        assertEquals(testOrder.getOrderNumber(), result.getOrderNumber());
        verify(orderRepository, times(1)).findByOrderNumber("ORD-20251125120000-1234");
    }

    @Test
    void testGetAllOrders_Success() {
        // Arrange
        when(orderRepository.findAll()).thenReturn(Arrays.asList(testOrder));

        // Act
        List<OrderDTO> results = orderService.getAllOrders();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testGetOrdersByStatus_Success() {
        // Arrange
        when(orderRepository.findByStatus(Order.OrderStatus.PENDING))
                .thenReturn(Arrays.asList(testOrder));

        // Act
        List<OrderDTO> results = orderService.getOrdersByStatus(Order.OrderStatus.PENDING);

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(Order.OrderStatus.PENDING, results.get(0).getStatus());
        verify(orderRepository, times(1)).findByStatus(Order.OrderStatus.PENDING);
    }

    @Test
    void testUpdateOrderStatus_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        OrderDTO result = orderService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);

        // Assert
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testUpdateOrderStatus_InvalidTransition_ThrowsException() {
        // Arrange
        testOrder.setStatus(Order.OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus(1L, Order.OrderStatus.PENDING);
        });

        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrder_RestoresStock() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        int initialStock = testProduct.getQuantity();

        // Act
        orderService.cancelOrder(1L);

        // Assert
        verify(orderRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testConfirmOrder_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // Act
        OrderDTO result = orderService.confirmOrder(1L);

        // Assert
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCalculateOrderTotal_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        List<OrderItemDTO> items = Arrays.asList(testOrderItemDTO);

        // Act
        BigDecimal result = orderService.calculateOrderTotal(items);

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("250.00"), result);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testCalculateOrderTotal_EmptyItems_ReturnsZero() {
        // Act
        BigDecimal result = orderService.calculateOrderTotal(new ArrayList<>());

        // Assert
        assertEquals(BigDecimal.ZERO, result);
    }
}