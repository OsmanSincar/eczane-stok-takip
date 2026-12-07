package com.eczane.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void hasLetter_handlesTurkishCharacters() {
        assertTrue(ValidationUtil.hasLetter("Parol"));
        assertTrue(ValidationUtil.hasLetter("123ğüşıöç"));
        assertFalse(ValidationUtil.hasLetter("123456"));
        assertFalse(ValidationUtil.hasLetter(null));
    }

    @Test
    void isValidBarcode_validatesDigitsAndLength() {
        assertTrue(ValidationUtil.isValidBarcode("8699514010012"));
        assertTrue(ValidationUtil.isValidBarcode("12345"));
        assertFalse(ValidationUtil.isValidBarcode("1234"));
        assertFalse(ValidationUtil.isValidBarcode("86995ABC"));
        assertFalse(ValidationUtil.isValidBarcode(" "));
    }

    @Test
    void isValidPhone_acceptsFormattedTurkishNumbers() {
        assertTrue(ValidationUtil.isValidPhone("0212 550 23 45"));
        assertTrue(ValidationUtil.isValidPhone("+90 (532) 123-45-67"));
        assertFalse(ValidationUtil.isValidPhone("12345"));
        assertFalse(ValidationUtil.isValidPhone("0212 ABC 12 34"));
    }

    @Test
    void isValidEmail_validatesStandardAddresses() {
        assertTrue(ValidationUtil.isValidEmail("siparis@megaecza.com"));
        assertFalse(ValidationUtil.isValidEmail("hatali-mail"));
        assertFalse(ValidationUtil.isValidEmail("a@b"));
    }

    @Test
    void numericParsers_supportTurkishCommaAndRejectInvalidValues() {
        assertEquals(25, ValidationUtil.parsePositiveInt("25", "Adet"));
        assertEquals(0, ValidationUtil.parseNonNegativeInt("0", "Kritik"));
        assertEquals(42.5, ValidationUtil.parsePositiveDouble("42,50", "Fiyat"), 0.001);

        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveInt("0", "Adet"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parseNonNegativeInt("-1", "Kritik"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveDouble("0", "Fiyat"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.parsePositiveDouble("abc", "Fiyat"));
    }
}
