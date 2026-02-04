package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * RECEIPT SERVICE - Version 2.0
 * 
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: receipt printing logic changes
 * - It does NOT handle banking operations (that's CustomerServiceImpl)
 * - It does NOT handle hardware management (that's HardwareServiceImpl)
 * - It ONLY generates and manages receipt printing
 *
 * OOP - ABSTRACTION:
 * This service abstracts the complexity of receipt generation and printing.
 * CustomerServiceImpl doesn't know HOW receipts are generated, just THAT they are.
 * This allows changing receipt format without affecting customer operations.
 *
 * OOP - ENCAPSULATION:
 * - Receipt formatting logic is hidden inside this service
 * - Hardware checks are delegated to HardwareService
 * - Transaction logging is encapsulated
 * All implementation details are private to this service.
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * CustomerServiceImpl depends on IHardwareService (not HardwareServiceImpl).
 * ReceiptService depends on IHardwareService (not HardwareServiceImpl).
 * This loose coupling allows changing implementations without breaking code.
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * - OPEN for extension: receipt format can be extended (add new fields, details)
 * - CLOSED for modification: core receipt methods don't change
 * Example: Can add new receipt types (mini receipt, detailed receipt) without modifying existing code
 *
 * KEY RESPONSIBILITIES:
 * - Generate transaction receipts (formatted output)
 * - Check if ATM can print (has ink and paper)
 * - Consume receipt supplies after printing
 * - Format transaction details
 *
 * Version 2.0 Changes:
 * - Now tracks receipt printing for each transaction
 * - Automatically reduces ink (-5%) and paper (-5 sheets) per transaction
 * - Provides formatted receipt output to customer
 * - Checks hardware availability before attempting to print
 *
 * Benefits:
 * - Clear focus: only receipt concerns
 * - Reusable receipt generation logic
 * - Easy to change receipt format
 * - Centralized receipt printing logic
 * - Can be tested independently
 */
public class ReceiptService {
    
    /**
     * Format and display a transaction receipt
     * 
     * ENCAPSULATION: Hides receipt formatting details
     * Handles:
     * - Formatting transaction details
     * - Checking if ATM can print
     * - Consuming supplies from hardware
     * - Displaying receipt to customer
     * 
     * @param transactionType Type of transaction (DEPOSIT/WITHDRAW/TRANSFER)
     * @param account The account associated with the transaction
     * @param user The logged-in customer making the transaction
     * @param amount The transaction amount
     * @param newBalance The account balance after transaction
     */
    public static void printTransactionReceipt(String transactionType, Account account, User user,
                                               double amount, double newBalance) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        
        // Check if ATM can print receipt
        if (!hardwareService.canPrintReceipt()) {
            System.out.println("\n⚠️  WARNING: ATM cannot print receipt!");
            if (hardwareService.getHardwareStatus().getInkLevel() <= 0) {
                System.out.println("   ❌ No ink available");
            }
            if (hardwareService.getHardwareStatus().getPaperLevel() <= 0) {
                System.out.println("   ❌ No paper available");
            }
            System.out.println("   Please contact ATM technician\n");
            return;
        }
        
        // Print receipt
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║         TRANSACTION RECEIPT        ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Customer: " + String.format("%-25s║", user.getUsername()));
        System.out.println("║ Account: " + String.format("%-27s║", account.getAccountNumber()));
        System.out.println("║ Transaction: " + String.format("%-24s║", transactionType));
        System.out.println("║ Amount: " + String.format("%-29.2f║", amount));
        System.out.println("║ New Balance: " + String.format("%-24.2f║", newBalance));
        System.out.println("║ Date/Time: " + String.format("%-24s║", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        System.out.println("║                                    ║");
        System.out.println("║ ✓ Transaction Successful           ║");
        System.out.println("╚════════════════════════════════════╝\n");
        
        // Consume receipt supplies after successful print
        hardwareService.consumeReceiptSupplies();
    }
    
    /**
     * Print failed transaction receipt (without consuming supplies)
     * Used when transaction fails - no receipt needed
     */
    public static void printFailedTransactionNotice(String reason) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      TRANSACTION FAILED           ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ " + String.format("%-34s║", reason));
        System.out.println("║                                    ║");
        System.out.println("║ ❌ Transaction Cancelled          ║");
        System.out.println("╚════════════════════════════════════╝\n");
        
        // Note: No supplies consumed - transaction failed
    }
    
    /**
     * Print cash availability notice
     * Used when customer requests more cash than ATM has
     */
    public static void printPartialCashNotice(double requested, double available, double given) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║    PARTIAL CASH WITHDRAWAL        ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Amount Requested: " + String.format("%.2f€%-15s║", requested, ""));
        System.out.println("║ Available in ATM: " + String.format("%.2f€%-14s║", available, ""));
        System.out.println("║ Amount Given: " + String.format("%.2f€%-18s║", given, ""));
        System.out.println("║                                    ║");
        System.out.println("║ ATM has insufficient cash         ║");
        System.out.println("║ Partial withdrawal processed      ║");
        System.out.println("╚════════════════════════════════════╝\n");
    }
    
    /**
     * Print insufficient supplies notice
     * Called when ATM can't print receipt (no paper/ink)
     */
    public static void printInsufficientSuppliesNotice() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║   ATM SUPPLIES INSUFFICIENT       ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Cannot complete transaction:       ║");
        System.out.println("║                                    ║");
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        if (hardware.getInkLevel() <= 0) {
            System.out.println("║ ❌ Ink cartridge empty             ║");
        }
        if (hardware.getPaperLevel() <= 0) {
            System.out.println("║ ❌ Paper tray empty                ║");
        }
        
        System.out.println("║                                    ║");
        System.out.println("║ Please contact ATM technician      ║");
        System.out.println("╚════════════════════════════════════╝\n");
    }
    
    /**
     * Print insufficient cash notice
     * Called when ATM doesn't have enough cash for withdrawal
     */
    public static void printInsufficientCashNotice(double requested, double available) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║   ATM CASH INSUFFICIENT           ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Amount Requested: " + String.format("%.2f€%-15s║", requested, ""));
        System.out.println("║ Cash Available: " + String.format("%.2f€%-17s║", available, ""));
        System.out.println("║                                    ║");
        System.out.println("║ Please request a smaller amount    ║");
        System.out.println("╚════════════════════════════════════╝\n");
    }
    
    /**
     * ALARM SYSTEM: Print low supplies warning
     * Shows current resource levels when ATM is running low
     * Called before transaction to warn customer
     */
    public static void printLowSuppliesAlarm() {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      ⚠️  ALARM: LOW SUPPLIES      ║");
        System.out.println("╠════════════════════════════════════╣");
        
        if (hardware.getInkLevel() <= 20) {
            System.out.println("║ 🔴 INK RUNNING LOW: " + String.format("%d%%%24s║", 
                    hardware.getInkLevel(), ""));
        }
        if (hardware.getPaperLevel() <= 10) {
            System.out.println("║ 🔴 PAPER RUNNING LOW: " + String.format("%d sheets%19s║", 
                    hardware.getPaperLevel(), ""));
        }
        if (hardware.getTotalCashAmount() <= 1000) {
            System.out.println("║ 🔴 CASH RUNNING LOW: " + String.format("%.2f€%-18s║", 
                    hardware.getTotalCashAmount(), ""));
        }
        
        System.out.println("║                                    ║");
        System.out.println("║ ⚠️  Supplies are critically low.   ║");
        System.out.println("║ You may experience service delays  ║");
        System.out.println("║ Please contact the technician.     ║");
        System.out.println("╚════════════════════════════════════╝\n");
    }
    
    /**
     * ALARM SYSTEM: Print low cash warning
     * Shows current ATM cash when running low
     */
    public static void printLowCashAlarm() {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║    ⚠️  ALARM: LOW CASH RESERVES   ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Current ATM Cash: " + String.format("%.2f€%-13s║", 
                hardware.getTotalCashAmount(), ""));
        System.out.println("║                                    ║");
        System.out.println("║ 🔴 Cash reserves are running low!  ║");
        System.out.println("║ You may not be able to withdraw    ║");
        System.out.println("║ large amounts                      ║");
        System.out.println("╚════════════════════════════════════╝\n");
    }
}
