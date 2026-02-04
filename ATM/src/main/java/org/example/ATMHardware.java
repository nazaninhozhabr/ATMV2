package org.example;

import jakarta.persistence.*;

/**
 * ATM HARDWARE ENTITY - Version 2.0
 * 
 * OOP - ENCAPSULATION:
 * This entity encapsulates ATM hardware state.
 * - Private fields hide internal hardware data
 * - Public getters provide controlled access
 * - Setters allow updates from hardware service only
 * - Protects hardware data integrity
 *
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: ATM hardware state structure changes
 * - It does NOT handle hardware refilling logic (that's HardwareService)
 * - It does NOT handle transaction receipt logic (that's ReceiptService)
 * - It ONLY represents hardware state/configuration
 *
 * OOP - ABSTRACTION:
 * This class abstracts the concept of "ATM Hardware State" in the system.
 * Other classes don't need to know HOW hardware data is persisted.
 * They just use ATMHardware objects through this interface.
 *
 * ASSOCIATION:
 * This is a singleton hardware state - there's only one ATM per instance.
 * Future: could have multiple ATMs with their own hardware records.
 *
 * VERSION TRACKING:
 * Maintains hardware, software, and firmware versions for:
 * - Upgrade tracking (technicians can see current versions)
 * - Compatibility checking (future use)
 * - Audit trail (what versions were used for transactions)
 */
@Entity
@Table(name = "atm_hardware")
public class ATMHardware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    // ==========================================
    // CASH DENOMINATIONS - Track cash reserves
    // ==========================================
    @Column(name = "cash_5")
    private int cash5;          // Amount of 5 euro notes
    
    @Column(name = "cash_10")
    private int cash10;         // Amount of 10 euro notes
    
    @Column(name = "cash_20")
    private int cash20;         // Amount of 20 euro notes
    
    @Column(name = "cash_50")
    private int cash50;         // Amount of 50 euro notes
    
    @Column(name = "cash_100")
    private int cash100;        // Amount of 100 euro notes
    
    // ==========================================
    // CONSUMABLES - Track supplies for receipts
    // ==========================================
    @Column(name = "ink_level")
    private int inkLevel;       // Ink level: 0-100 (percentage)
                                // Decreases by 5% per transaction with receipt
    
    @Column(name = "paper_level")
    private int paperLevel;     // Paper level: count of sheets available
                                // Decreases by 5 sheets per transaction with receipt
    
    // ==========================================
    // VERSION TRACKING - For upgrades
    // ==========================================
    @Column(name = "hardware_v")
    private String hardwareVersion;     // e.g., "2.0.0"
    
    @Column(name = "software_v")
    private String softwareVersion;     // e.g., "1.0.0"
    
    @Column(name = "firmware_v")
    private String firmwareVersion;     // e.g., "1.5.0"
    
    // ========== CONSTRUCTORS ==========
    public ATMHardware() {
        // Default constructor for JPA
    }
    
    public ATMHardware(int cash5, int cash10, int cash20, int cash50, int cash100,
                       int inkLevel, int paperLevel, String hwV, String swV, String fwV) {
        this.cash5 = cash5;
        this.cash10 = cash10;
        this.cash20 = cash20;
        this.cash50 = cash50;
        this.cash100 = cash100;
        this.inkLevel = inkLevel;
        this.paperLevel = paperLevel;
        this.hardwareVersion = hwV;
        this.softwareVersion = swV;
        this.firmwareVersion = fwV;
    }
    
    // ========== GETTERS ==========
    // ENCAPSULATION: Public read access to hardware state
    
    public int getId() {
        return id;
    }
    
    public int getCash5() { return cash5; }
    public int getCash10() { return cash10; }
    public int getCash20() { return cash20; }
    public int getCash50() { return cash50; }
    public int getCash100() { return cash100; }
    
    public int getInkLevel() { return inkLevel; }
    public int getPaperLevel() { return paperLevel; }
    
    public String getHardwareVersion() { return hardwareVersion; }
    public String getSoftwareVersion() { return softwareVersion; }
    public String getFirmwareVersion() { return firmwareVersion; }
    
    // ========== SETTERS ==========
    // ENCAPSULATION: Controlled write access
    // Used by HardwareService to update hardware state
    
    public void setCash5(int amount) { this.cash5 = amount; }
    public void setCash10(int amount) { this.cash10 = amount; }
    public void setCash20(int amount) { this.cash20 = amount; }
    public void setCash50(int amount) { this.cash50 = amount; }
    public void setCash100(int amount) { this.cash100 = amount; }
    
    public void setInkLevel(int level) { this.inkLevel = level; }
    public void setPaperLevel(int sheets) { this.paperLevel = sheets; }
    
    public void setHardwareVersion(String version) { this.hardwareVersion = version; }
    public void setSoftwareVersion(String version) { this.softwareVersion = version; }
    public void setFirmwareVersion(String version) { this.firmwareVersion = version; }
    
    // ========== HELPER METHODS ==========
    
    /**
     * ENCAPSULATION: Helper method for checking total cash available
     * Used by HardwareService to determine if withdrawal is possible
     * 
     * @return Total cash in all denominations
     */
    public double getTotalCashAmount() {
        return (cash5 * 5) + (cash10 * 10) + (cash20 * 20) + 
               (cash50 * 50) + (cash100 * 100);
    }
    
    /**
     * ENCAPSULATION: Check if ATM has consumables for receipts
     * Used before generating receipts
     */
    public boolean canPrintReceipt() {
        return inkLevel > 0 && paperLevel > 0;
    }
    
    /**
     * ENCAPSULATION: Check if ATM has enough cash for withdrawal
     * 
     * @param amount Amount requested by customer
     * @return true if ATM has this amount in cash
     */
    public boolean hasEnoughCash(double amount) {
        return getTotalCashAmount() >= amount;
    }
    
    /**
     * VERSION 2.0 - DENOMINATION VERIFICATION:
     * Check if exact amount can be withdrawn using available denominations.
     * Uses greedy algorithm: prioritize larger denominations first
     * 
     * Example:
     * - If ATM has only 100€ notes, cannot withdraw 5€ (returns false)
     * - If ATM has 1x5€ + 10x10€, can withdraw 25€ (returns true)
     * - If ATM has 0 denominations, cannot withdraw (returns false)
     * 
     * This is the REAL CHECK - simulates actual withdrawal to verify it's possible
     * 
     * @param amount Amount requested by customer
     * @return true if exact amount can be made with available denominations
     */
    public boolean canMakeDenominations(double amount) {
        // Convert to integer to avoid floating point issues
        int amountNeeded = (int) amount;
        
        if (amountNeeded <= 0 || getTotalCashAmount() < amountNeeded) {
            return false;
        }
        
        // Simulate greedy algorithm: can we make this exact amount?
        int remaining = amountNeeded;
        
        // Try using 100 euro notes
        int use100 = Math.min(remaining / 100, this.cash100);
        remaining -= use100 * 100;
        
        // Try using 50 euro notes
        int use50 = Math.min(remaining / 50, this.cash50);
        remaining -= use50 * 50;
        
        // Try using 20 euro notes
        int use20 = Math.min(remaining / 20, this.cash20);
        remaining -= use20 * 20;
        
        // Try using 10 euro notes
        int use10 = Math.min(remaining / 10, this.cash10);
        remaining -= use10 * 10;
        
        // Try using 5 euro notes
        int use5 = Math.min(remaining / 5, this.cash5);
        remaining -= use5 * 5;
        
        // If remaining is 0, we made exact amount
        return remaining == 0;
    }
    
    /**
     * VERSION 2.0 - CALCULATE MAXIMUM WITHDRAWAL:
     * Returns the maximum amount that can actually be withdrawn with current denominations.
     * Uses greedy algorithm starting from largest denomination.
     * 
     * Example:
     * - ATM has: 0x5€, 0x10€, 0x20€, 0x50€, 20x100€ = max withdrawal is 2000€
     * - ATM has: 1x5€, 1x10€, 1x20€, 1x50€, 0x100€ = max withdrawal is 85€ (not 100)
     * 
     * This tells customer what amount they can actually withdraw
     * 
     * @return Maximum amount that can be withdrawn with current denominations
     */
    public double getMaxWithdrawable() {
        // Start with total, but verify it's actually makeable
        double total = getTotalCashAmount();
        
        // Quick check: if we can make the exact total, return it
        if (canMakeDenominations(total)) {
            return total;
        }
        
        // Otherwise, find the actual max by checking downward
        for (int testAmount = (int) total; testAmount >= 5; testAmount--) {
            if (testAmount % 5 == 0 && canMakeDenominations(testAmount)) {
                return testAmount;
            }
        }
        
        return 0; // No valid amount can be withdrawn
    }
    
    @Override
    public String toString() {
        return "ATMHardware{" +
                "cash5=" + cash5 +
                ", cash10=" + cash10 +
                ", cash20=" + cash20 +
                ", cash50=" + cash50 +
                ", cash100=" + cash100 +
                ", inkLevel=" + inkLevel + "%" +
                ", paperLevel=" + paperLevel + " sheets" +
                ", hw_v=" + hardwareVersion +
                ", sw_v=" + softwareVersion +
                ", fw_v=" + firmwareVersion +
                '}';
    }
}
