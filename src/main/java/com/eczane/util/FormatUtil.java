package com.eczane.util;

import java.util.Locale;

/**
 * Sayı ve para birimi biçimlendirme yardımcıları.
 */
public final class FormatUtil {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    private FormatUtil() {
    }

    public static String formatCurrency(double amount) {
        return String.format(TR_LOCALE, "%,.2f ₺", amount);
    }

    public static String formatNumber(double value) {
        return String.format(TR_LOCALE, "%.2f", value);
    }
}
