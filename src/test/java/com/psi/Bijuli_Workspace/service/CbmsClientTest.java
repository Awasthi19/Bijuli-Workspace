package com.psi.Bijuli_Workspace.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CbmsClientTest {
    @Test
    void numericBuyerPanIsSerializedAsNumber() {
        assertEquals(new BigDecimal("123456789"), CbmsClient.numericBuyerPan(" 123456789 "));
    }

    @Test
    void missingBuyerPanIsSentAsJsonNull() {
        assertNull(CbmsClient.numericBuyerPan("  "));
    }

    @Test
    void nonNumericBuyerPanIsRejectedBeforeCallingCbms() {
        assertThrows(IllegalArgumentException.class, () -> CbmsClient.numericBuyerPan("PAN-123"));
    }
}
