package com.iiitb.inventorymanagement.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculationUtils {

    public static BigDecimal calculateSubtotal(BigDecimal unitPrice, Integer quantity) {
        if (unitPrice == null || quantity == null) {
            throw new IllegalArgumentException("Unit price and quantity cannot be null");
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateTotal(BigDecimal... amounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal amount : amounts) {
            if (amount != null) {
                total = total.add(amount);
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal applyDiscount(BigDecimal amount, BigDecimal discountPercentage) {
        if (amount == null || discountPercentage == null) {
            throw new IllegalArgumentException("Amount and discount percentage cannot be null");
        }
        if (discountPercentage.compareTo(BigDecimal.ZERO) < 0 ||
                discountPercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        BigDecimal discount = amount.multiply(discountPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return amount.subtract(discount);
    }

    public static int calculateNewStock(int currentStock, int quantity, boolean isAddition) {
        if (isAddition) {
            return currentStock + quantity;
        } else {
            return currentStock - quantity;
        }
    }
}