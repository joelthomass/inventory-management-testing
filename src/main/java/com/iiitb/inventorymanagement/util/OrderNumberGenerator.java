package com.iiitb.inventorymanagement.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class OrderNumberGenerator {

    private static final String PREFIX = "ORD";
    private static final Random random = new Random();

    public static String generate() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int randomNum = 1000 + random.nextInt(9000); // 4-digit random number
        return PREFIX + "-" + timestamp + "-" + randomNum;
    }

    public static boolean isValidOrderNumber(String orderNumber) {
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            return false;
        }
        // Format: ORD-yyyyMMddHHmmss-####
        String regex = "^ORD-\\d{14}-\\d{4}$";
        return orderNumber.matches(regex);
    }
}
