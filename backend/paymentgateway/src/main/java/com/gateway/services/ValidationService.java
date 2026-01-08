package com.gateway.services;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Service;

@Service
public class ValidationService {

    // VPA Validation for UPI
    public boolean validateVPA(String vpa) {
        if (vpa == null || vpa.isEmpty()) {
            return false;
        }
        return vpa.matches("^[a-zA-Z0-9._-]+@[a-zA-Z0-9]+$");
    }

    // Luhn Algorithm for Card Validation
    public boolean validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return false;
        }
        String cleaned = cardNumber.replaceAll("[\\s-]", "");
        if (!cleaned.matches("\\d{13,19}")) {
            return false;
        }
        return isValidLuhn(cleaned);
    }

    private boolean isValidLuhn(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    // Card Network Detection
    public String detectCardNetwork(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "unknown";
        }
        String cleaned = cardNumber.replaceAll("[\\s-]", "");
        if (cleaned.isEmpty()) {
            return "unknown";
        }
        if (cleaned.startsWith("4")) {
            return "visa";
        }
        if (cleaned.length() >= 2) {
            String firstTwo = cleaned.substring(0, 2);
            if (firstTwo.matches("5[1-5]")) {
                return "mastercard";
            }
            if (firstTwo.equals("34") || firstTwo.equals("37")) {
                return "amex";
            }
            if (firstTwo.equals("60") || firstTwo.equals("65")) {
                return "rupay";
            }
            if (firstTwo.matches("8[1-9]")) {
                return "rupay";
            }
        }
        return "unknown";
    }

    // Expiry Validation
    public boolean validateExpiry(String month, String year) {
        try {
            int monthInt = Integer.parseInt(month);
            int yearInt = Integer.parseInt(year);
            if (monthInt < 1 || monthInt > 12) {
                return false;
            }
            if (year.length() == 2) {
                yearInt = 2000 + yearInt;
            }
            YearMonth expiryMonth = YearMonth.of(yearInt, monthInt);
            YearMonth currentMonth = YearMonth.now();
            return !expiryMonth.isBefore(currentMonth);
        } catch (NumberFormatException | DateTimeParseException e) {
            return false;
        }
    }
}
