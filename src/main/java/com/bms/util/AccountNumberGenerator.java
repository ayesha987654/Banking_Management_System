package com.bms.util;

import java.util.UUID;

public class AccountNumberGenerator {

    public static String generateAccountNumber() {

        String uniquePart = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();

        return "BMS" + uniquePart;
    }
}
