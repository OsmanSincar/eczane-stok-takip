package com.eczane.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    @Test
    void parseFlexible_parsesIsoAndDisplayFormats() {
        assertEquals(LocalDate.of(2026, 5, 18), DateUtil.parseFlexible("2026-05-18"));
        assertEquals(LocalDate.of(2026, 5, 18), DateUtil.parseFlexible("18.05.2026"));
    }

    @Test
    void parseFlexible_rejectsBlankAndInvalidStrings() {
        assertThrows(IllegalArgumentException.class, () -> DateUtil.parseFlexible(null));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.parseFlexible("   "));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.parseFlexible("2026/05/18"));
    }

    @Test
    void formatMethods_returnExpectedStrings() {
        LocalDate date = LocalDate.of(2026, 12, 7);
        assertEquals("07.12.2026", DateUtil.formatDisplay(date));
        assertEquals("2026-12-07", DateUtil.formatIso(date));
        assertEquals("", DateUtil.formatDisplay(null));
        assertEquals("", DateUtil.formatIso(null));
    }

    @Test
    void expirationChecks_detectExpiredAndExpiringWithinMonths() {
        LocalDate ref = LocalDate.of(2026, 6, 1);

        assertTrue(DateUtil.isExpired(LocalDate.of(2026, 5, 31), ref));
        assertFalse(DateUtil.isExpired(LocalDate.of(2026, 6, 1), ref));
        assertFalse(DateUtil.isExpired(LocalDate.of(2026, 6, 2), ref));

        assertTrue(DateUtil.isExpiringWithinMonths(LocalDate.of(2026, 5, 1), 3, ref));
        assertTrue(DateUtil.isExpiringWithinMonths(LocalDate.of(2026, 9, 1), 3, ref));
        assertFalse(DateUtil.isExpiringWithinMonths(LocalDate.of(2026, 9, 2), 3, ref));
    }
}
