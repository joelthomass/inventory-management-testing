package com.iiitb.inventorymanagement.dto;

import com.iiitb.inventorymanagement.model.Order;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id;
    private String orderNumber;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Customer email is required")
    private String customerEmail;

    @NotEmpty(message = "Order must contain at least one item")
    private List<OrderItemDTO> items;

    private BigDecimal totalAmount;
    private Order.OrderStatus status;
}