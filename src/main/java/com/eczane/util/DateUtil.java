package com.eczane.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Tarih ve zaman biçimlendirme, ayrıştırma ve son kullanma tarihi kontrolleri için yardımcı sınıf.
 */
public final class DateUtil {

    public static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private DateUtil() {
    }

    /**
     * Hem ISO (yyyy-MM-dd) hem de Türkçe gösterim (dd.MM.yyyy) formatındaki tarihleri ayrıştırır.
     */
    public static LocalDate parseFlexible(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Tarih metni boş olamaz.");
        }
        String trimmed = dateStr.trim();
        try {
            return LocalDate.parse(trimmed, ISO_FORMATTER);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(trimmed, DISPLAY_FORMATTER);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Geçersiz tarih formatı: " + dateStr, ex);
            }
        }
    }

    public static String formatDisplay(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_FORMATTER);
    }

    public static String formatIso(LocalDate date) {
        return date == null ? "" : date.format(ISO_FORMATTER);
    }

    public static String todayDisplay() {
        return formatDisplay(LocalDate.now());
    }

    public static String nowTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }

    public static boolean isExpired(LocalDate skt, LocalDate referenceDate) {
        if (skt == null || referenceDate == null) {
            return false;
        }
        return skt.isBefore(referenceDate);
    }

    public static boolean isExpired(LocalDate skt) {
        return isExpired(skt, LocalDate.now());
    }

    /**
     * Son kullanma tarihi referans tarihten itibaren belirtilen ay içinde dolacak veya zaten dolmuşsa true döner.
     */
    public static boolean isExpiringWithinMonths(LocalDate skt, int months, LocalDate referenceDate) {
        if (skt == null || referenceDate == null) {
            return false;
        }
        LocalDate threshold = referenceDate.plusMonths(months);
        return !skt.isAfter(threshold);
    }

    public static boolean isExpiringWithinMonths(LocalDate skt, int months) {
        return isExpiringWithinMonths(skt, months, LocalDate.now());
    }
}
