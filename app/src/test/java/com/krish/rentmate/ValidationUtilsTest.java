package com.krish.rentmate;

import org.junit.Test;
import static org.junit.Assert.*;

import com.krish.rentmate.utils.ValidationUtils;

public class ValidationUtilsTest {

    @Test
    public void testIsNotEmpty() {
        assertTrue(ValidationUtils.isNotEmpty("RentMate"));
        assertFalse(ValidationUtils.isNotEmpty("   "));
        assertFalse(ValidationUtils.isNotEmpty(null));
    }

    @Test
    public void testIsValidPassword() {
        assertTrue(ValidationUtils.isValidPassword("password123"));
        assertFalse(ValidationUtils.isValidPassword("short"));
        assertFalse(ValidationUtils.isValidPassword(null));
    }

    @Test
    public void testIsValidPhone() {
        assertTrue(ValidationUtils.isValidPhone("9876543210"));
        assertTrue(ValidationUtils.isValidPhone("+91 98765 43210"));
        assertFalse(ValidationUtils.isValidPhone("12345"));
        assertFalse(ValidationUtils.isValidPhone(null));
    }
}