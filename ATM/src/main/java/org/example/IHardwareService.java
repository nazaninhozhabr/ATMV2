package org.example;

/**
 * HARDWARE SERVICE INTERFACE - Version 2.0
 * 
 * INTERFACE SEGREGATION PRINCIPLE (ISP):
 * This interface segregates hardware management operations from customer/technician logic.
 * Provides focused methods for:
 * - Checking hardware status (cash, ink, paper)
 * - Refilling consumables (ink, paper, cash)
 * - Managing hardware versions
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * TechnicianServiceImpl and CustomerServiceImpl depend on this interface,
 * not on the concrete HardwareServiceImpl.
 * This allows different hardware management strategies without modifying existing code.
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * - OPEN for extension: new hardware operations can be added
 * - CLOSED for modification: existing code doesn't change
 * 
 * OOP - POLYMORPHISM:
 * Different implementations could provide:
 * - HardwareServiceImpl (basic implementation)
 * - HardwareServiceWithCache (caches hardware state)
 * - HardwareServiceWithRemoteMonitoring (sends alerts when low)
 *
 * Benefits:
 * - Clear separation of hardware concerns
 * - Technician operations focused on hardware management
 * - Customer operations can check hardware availability
 * - Easy to mock for testing
 */
public interface IHardwareService {
    
    /**
     * Get current hardware state
     * Used by TechnicianService to display to technician
     * 
     * @return ATMHardware object with current state
     */
    ATMHardware getHardwareStatus();
    
    /**
     * Check if ATM has enough cash for withdrawal
     * Used by CustomerService before processing withdrawal
     * 
     * @param amount Amount requested
     * @return true if ATM has enough cash
     */
    boolean hasEnoughCash(double amount);
    
    /**
     * Check if ATM can print receipt (has ink and paper)
     * Used by CustomerService and ReceiptService
     * 
     * @return true if both ink and paper are available
     */
    boolean canPrintReceipt();
    
    /**
     * Reduce consumables after transaction
     * Used after each transaction that requires a receipt
     * - Ink: reduced by 5%
     * - Paper: reduced by 5 sheets
     */
    void consumeReceiptSupplies();
    
    /**
     * Refill cash in ATM
     * Used by technician to replenish cash
     * 
     * @param cash5 Amount of 5 euro notes to add
     * @param cash10 Amount of 10 euro notes to add
     * @param cash20 Amount of 20 euro notes to add
     * @param cash50 Amount of 50 euro notes to add
     * @param cash100 Amount of 100 euro notes to add
     */
    void refillCash(int cash5, int cash10, int cash20, int cash50, int cash100);
    
    /**
     * Refill ink in ATM
     * Used by technician to refill ink cartridge
     * 
     * @param amount New ink level (0-100)
     */
    void refillInk(int amount);
    
    /**
     * Refill paper in ATM
     * Used by technician to add paper
     * 
     * @param sheets Number of sheets to add
     */
    void refillPaper(int sheets);
    
    /**
     * Upgrade hardware version
     * Used by technician during hardware upgrade
     * 
     * @param newVersion New hardware version (e.g., "2.1.0")
     */
    void upgradeHardware(String newVersion);
    
    /**
     * Upgrade software version
     * Used by technician during software upgrade
     * 
     * @param newVersion New software version (e.g., "1.1.0")
     */
    void upgradeSoftware(String newVersion);
    
    /**
     * Upgrade firmware version
     * Used by technician during firmware upgrade
     * 
     * @param newVersion New firmware version (e.g., "1.5.0")
     */
    void upgradeFirmware(String newVersion);
    
    /**
     * Perform diagnostics on ATM hardware
     * Used by technician to check hardware health
     * 
     * @return Diagnostic report as string
     */
    String runDiagnostics();
    
    /**
     * Check if ink is running low (alarm threshold)
     * Low ink threshold: <= 20%
     * Used to trigger alarm warnings before transactions
     * 
     * @return true if ink is at critical/low level
     */
    boolean isInkLow();
    
    /**
     * Check if paper is running low (alarm threshold)
     * Low paper threshold: <= 10 sheets
     * Used to trigger alarm warnings before transactions
     * 
     * @return true if paper is at critical/low level
     */
    boolean isPaperLow();
    
    /**
     * Check if ATM cash is running low (alarm threshold)
     * Low cash threshold: <= 1000 euros total
     * Used to trigger alarm warnings before withdrawals
     * 
     * @return true if ATM cash is at critical/low level
     */
    boolean isCashLow();
}
