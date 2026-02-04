package org.example.tests;

import org.example.ATMHardware;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ATMHardwareUnitTest {

    @Test
    public void canPrintReceipt_requiresInkAndPaper() {
        // Arrange: hardware with both ink and paper available
        ATMHardware hardware = new ATMHardware();
        hardware.setInkLevel(10);
        hardware.setPaperLevel(5);

        // Assert: receipt can be printed
        assertTrue(hardware.canPrintReceipt());
    }

    @Test
    public void canPrintReceipt_failsWhenInkOrPaperIsZero() {
        // Arrange: hardware missing ink
        ATMHardware noInk = new ATMHardware();
        noInk.setInkLevel(0);
        noInk.setPaperLevel(10);

        // Arrange: hardware missing paper
        ATMHardware noPaper = new ATMHardware();
        noPaper.setInkLevel(10);
        noPaper.setPaperLevel(0);

        // Assert: receipt cannot be printed when ink or paper is missing
        assertFalse(noInk.canPrintReceipt());
        assertFalse(noPaper.canPrintReceipt());
    }
}
