package com.wiredworld;

import com.wiredworld.core.AddressModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** REQ-NET-02: supernet must be /16; ID X maps to 10.10.X.0/24 in the default supernet. */
class SubnetDerivationTest {

    @Test
    void defaultSupernetDerivation() {
        AddressModel model = AddressModel.defaultModel();
        assertEquals("10.10.0.0/24", model.subnetCidr(0));
        assertEquals("10.10.255.0/24", model.subnetCidr(255));
        assertEquals("10.10.5.0/24", model.subnetCidr(5));
        assertEquals("10.10.5.254", model.gatewayAddress(5));
    }

    @Test
    void customSupernetDerivation() {
        AddressModel model = AddressModel.parse("192.168.0.0/16");
        assertEquals("192.168.42.0/24", model.subnetCidr(42));
        assertEquals("192.168.42.10", model.deviceAddress(42, 10));
    }

    @Test
    void non16SupernetRejected() {
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.10.0.0/24"));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.10.0.0/8"));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("not-a-cidr"));
        assertThrows(IllegalArgumentException.class, () -> AddressModel.parse("10.10.0.0/33"));
    }
}
