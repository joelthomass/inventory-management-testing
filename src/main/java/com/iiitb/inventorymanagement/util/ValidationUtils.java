package com.iiitb.inventorymanagement.util;

import java.math.BigDecimal;

public class ValidationUtils {

    public static boolean isValidPrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidQuantity(Integer quantity) {
        return quantity != null && quantity >= 0;
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    public static boolean isValidSKU(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        // SKU format: 3-20 alphanumeric characters, can include hyphens
        String skuRegex = "^[A-Za-z0-9-]{3,20}$";
        return sku.matches(skuRegex);
    }

    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        return input.trim();
    }
}