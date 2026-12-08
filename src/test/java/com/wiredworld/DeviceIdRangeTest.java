package com.wiredworld;

import com.wiredworld.core.AddressModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-NET-03: device IDs 1-253; 0, 254 and 255 are reserved. */
class DeviceIdRangeTest {

    @Test
    void validRange() {
        assertTrue(AddressModel.isValidDeviceId(1));
        assertTrue(AddressModel.isValidDeviceId(253));
        assertFalse(AddressModel.isValidDeviceId(0));
        assertFalse(AddressModel.isValidDeviceId(254));
        assertFalse(AddressModel.isValidDeviceId(255));
        assertFalse(AddressModel.isValidDeviceId(-1));
        assertFalse(AddressModel.isValidDeviceId(256));
    }

    @Test
    void reservedIdsRejectedForAddresses() {
        AddressModel model = AddressModel.defaultModel();
        assertThrows(IllegalArgumentException.class, () -> model.deviceAddress(5, 0));
        assertThrows(IllegalArgumentException.class, () -> model.deviceAddress(5, 254));
        assertThrows(IllegalArgumentException.class, () -> model.deviceAddress(5, 255));
    }
}
