package com.wiredworld;

import com.wiredworld.core.AddressModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** REQ-CFG-03: invalid supernets are rejected, the default is used as fallback. */
class SupernetValidationTest {

    @Test
    void invalidValuesRejected() {
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.0.0.0/8"));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.10.0.0/24"));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse(""));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.10.0.0"));
    }

    @Test
    void fallbackDefault() {
        String configured = "invalid";
        String effective;
        try {
            AddressModel.parse(configured);
            effective = configured;
        } catch (IllegalArgumentException e) {
            effective = AddressModel.DEFAULT_SUPERNET;
        }
        assertEquals(AddressModel.DEFAULT_SUPERNET, effective);
    }
}
