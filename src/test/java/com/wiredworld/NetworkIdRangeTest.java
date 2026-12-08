package com.wiredworld;

import com.wiredworld.core.AddressModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-NET-01: exactly 256 logical networks, IDs 0 to 255. */
class NetworkIdRangeTest {

    @Test
    void rangeIs0To255() {
        assertTrue(AddressModel.isValidNetworkId(0));
        assertTrue(AddressModel.isValidNetworkId(255));
        assertFalse(AddressModel.isValidNetworkId(-1));
        assertFalse(AddressModel.isValidNetworkId(256));
    }
}
