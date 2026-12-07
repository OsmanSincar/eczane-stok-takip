package com.eczane.util;

import java.util.regex.Pattern;

/**
 * Form ve servis katmanı girdi doğrulama yardımcıları.
 */
public final class ValidationUtil {

    private static final Pattern LETTER_PATTERN = Pattern.compile(".*[a-zA-ZğüşıöçĞÜŞİÖÇ].*");
    private static final Pattern BARCODE_PATTERN = Pattern.compile("\\d{5,20}");
    private static final Pattern PHONE_CLEANUP_PATTERN = Pattern.compile("[\\s\\-()+]");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean hasLetter(String value) {
        return value != null && LETTER_PATTERN.matcher(value).matches();
    }

    public static boolean isValidBarcode(String value) {
        if (isBlank(value)) {
            return false;
        }
        return BARCODE_PATTERN.matcher(value.trim()).matches();
    }

    public static boolean isValidPhone(String value) {
        if (isBlank(value)) {
            return false;
        }
        String digits = PHONE_CLEANUP_PATTERN.matcher(value.trim()).replaceAll("");
        return digits.matches("\\d{10,15}");
    }

    public static boolean isValidEmail(String value) {
        if (isBlank(value)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(value.trim()).matches();
    }

    public static int parsePositiveInt(String text, String fieldName) {
        int val = parseInt(text, fieldName);
        if (val <= 0) {
            throw new IllegalArgumentException(fieldName + " 0'dan büyük olmalıdır.");
        }
        return val;
    }

    public static int parseNonNegativeInt(String text, String fieldName) {
        int val = parseInt(text, fieldName);
        if (val < 0) {
            throw new IllegalArgumentException(fieldName + " negatif olamaz.");
        }
        return val;
    }

    public static double parsePositiveDouble(String text, String fieldName) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(fieldName + " boş bırakılamaz.");
        }
        String normalized = text.trim().replace(',', '.');
        try {
            double val = Double.parseDouble(normalized);
            if (!Double.isFinite(val) || val <= 0) {
                throw new IllegalArgumentException(fieldName + " 0'dan büyük olmalıdır.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " geçerli bir sayı olmalıdır.", ex);
        }
    }

    private static int parseInt(String text, String fieldName) {
        if (isBlank(text)) {
            throw new IllegalArgumentException(fieldName + " boş bırakılamaz.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " geçerli bir tam sayı olmalıdır.", ex);
        }
    }
}
