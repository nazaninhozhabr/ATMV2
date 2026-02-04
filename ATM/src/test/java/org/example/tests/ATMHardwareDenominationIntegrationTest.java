package org.example.tests;

import org.example.ATMHardware;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ATMHardwareDenominationIntegrationTest {

    @Test
    public void canMakeDenominations_usesAvailableCashMix() {
        // Arrange: provide one note of each denomination
        ATMHardware hardware = new ATMHardware();
        hardware.setCash100(1);
        hardware.setCash50(1);
        hardware.setCash20(1);
        hardware.setCash10(1);
        hardware.setCash5(1);

        // Assert: exact denomination succeeds and impossible amount fails
        assertTrue(hardware.canMakeDenominations(185));
        assertFalse(hardware.canMakeDenominations(7));
    }
}
