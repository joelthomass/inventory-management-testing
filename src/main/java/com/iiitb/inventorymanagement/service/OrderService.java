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
import com.iiitb.inventorymanagement.util.CalculationUtils;
import com.iiitb.inventorymanagement.util.OrderNumberGenerator;
import com.iiitb.inventorymanagement.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        log.info("Creating new order for customer: {}", orderDTO.getCustomerName());

        // Validate email
        if (!ValidationUtils.isValidEmail(orderDTO.getCustomerEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // Validate order items
        if (orderDTO.getItems() == null || orderDTO.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // Generate order number
        String orderNumber = OrderNumberGenerator.generate();

        // Create order entity
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .customerName(orderDTO.getCustomerName())
                .customerEmail(orderDTO.getCustomerEmail())
                .status(Order.OrderStatus.PENDING)
                .items(new ArrayList<>())
                .build();

        // Process order items and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO itemDTO : orderDTO.getItems()) {
            // Fetch product
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemDTO.getProductId()));

            // Check stock availability
            if (product.getQuantity() < itemDTO.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName() +
                                ". Available: " + product.getQuantity() +
                                ", Requested: " + itemDTO.getQuantity()
                );
            }

            // Check if product is active
            if (product.getStatus() != Product.ProductStatus.ACTIVE) {
                throw new IllegalArgumentException("Product is not available: " + product.getName());
            }

            // Calculate subtotal
            BigDecimal subtotal = CalculationUtils.calculateSubtotal(product.getPrice(), itemDTO.getQuantity());

            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemDTO.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(subtotal)
                    .build();

            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(subtotal);

            // Reduce product stock
            product.setQuantity(product.getQuantity() - itemDTO.getQuantity());
            productRepository.save(product);

            log.info("Added item to order - Product: {}, Quantity: {}, Subtotal: {}",
                    product.getName(), itemDTO.getQuantity(), subtotal);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with order number: {}, Total: {}",
                savedOrder.getOrderNumber(), totalAmount);

        return mapToDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        log.info("Fetching order with ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        return mapToDTO(order);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order with order number: {}", orderNumber);
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with order number: " + orderNumber));
        return mapToDTO(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(Order.OrderStatus status) {
        log.info("Fetching orders with status: {}", status);
        return orderRepository.findByStatus(status).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByCustomerEmail(String email) {
        log.info("Fetching orders for customer email: {}", email);
        return orderRepository.findByCustomerEmail(email).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, Order.OrderStatus newStatus) {
        log.info("Updating order status for ID: {} to {}", id, newStatus);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        Order.OrderStatus currentStatus = order.getStatus();

        // Validate status transition
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus
            );
        }

        // If cancelling, restore stock
        if (newStatus == Order.OrderStatus.CANCELLED && currentStatus != Order.OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order status updated successfully for ID: {}", id);
        return mapToDTO(updatedOrder);
    }

    @Transactional
    public void cancelOrder(Long id) {
        log.info("Cancelling order with ID: {}", id);
        updateOrderStatus(id, Order.OrderStatus.CANCELLED);
    }

    @Transactional
    public OrderDTO confirmOrder(Long id) {
        log.info("Confirming order with ID: {}", id);
        return updateOrderStatus(id, Order.OrderStatus.CONFIRMED);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateOrderTotal(List<OrderItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemDTO item : items) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + item.getProductId()));

            BigDecimal subtotal = CalculationUtils.calculateSubtotal(product.getPrice(), item.getQuantity());
            total = total.add(subtotal);
        }

        return total;
    }

    private void restoreStock(Order order) {
        log.info("Restoring stock for cancelled order: {}", order.getOrderNumber());

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            int restoredQuantity = product.getQuantity() + item.getQuantity();
            product.setQuantity(restoredQuantity);
            productRepository.save(product);

            log.info("Restored stock for product: {}, Quantity: {}",
                    product.getName(), item.getQuantity());
        }
    }

    private boolean isValidStatusTransition(Order.OrderStatus from, Order.OrderStatus to) {
        // Define valid transitions
        switch (from) {
            case PENDING:
                return to == Order.OrderStatus.CONFIRMED || to == Order.OrderStatus.CANCELLED;
            case CONFIRMED:
                return to == Order.OrderStatus.PROCESSING || to == Order.OrderStatus.CANCELLED;
            case PROCESSING:
                return to == Order.OrderStatus.SHIPPED || to == Order.OrderStatus.CANCELLED;
            case SHIPPED:
                return to == Order.OrderStatus.DELIVERED;
            case DELIVERED:
            case CANCELLED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    // Helper methods for mapping
    private OrderDTO mapToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .items(itemDTOs)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .build();
    }

    private OrderItemDTO mapItemToDTO(OrderItem item) {
        return OrderItemDTO.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .build();
    }
}