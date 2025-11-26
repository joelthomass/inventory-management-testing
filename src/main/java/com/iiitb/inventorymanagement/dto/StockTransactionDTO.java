package com.iiitb.inventorymanagement.dto;

import com.iiitb.inventorymanagement.model.StockTransaction;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransactionDTO {

    private Long id;

    @NotNull(message = "Product ID is required")
    private Long productId;

    private String productName;

    @NotNull(message = "Transaction type is required")
    private StockTransaction.TransactionType type;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private String notes;

    @NotBlank(message = "Performed by is required")
    private String performedBy;
}