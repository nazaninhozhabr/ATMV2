package org.example;

import org.hibernate.Session;
import java.util.List;
import java.util.Scanner;

/**
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: technician system operations.
 * It handles ONLY technician concerns (diagnostics, audit logs, hardware management).
 * Customer banking operations are NOT here - they're in CustomerServiceImpl.
 * Previously mixed together, now properly separated.
 * 
 * SINGLETON PATTERN:
 * Only ONE instance of TechnicianServiceImpl exists throughout the application.
 * - Private constructor prevents external instantiation
 * - Static getInstance() provides access to the single instance
 * - Lazy initialization: created only when first accessed
 * - Thread-safe implementation ensures correct behavior
 *
 * IMPLEMENTS ITechnicianService:
 * By implementing the ITechnicianService interface, this class provides
 * a concrete implementation of the technician operations contract.
 *
 * OOP - POLYMORPHISM:
 * This class is a polymorphic implementation of ITechnicianService.
 * Future implementations could provide different behaviors:
 * - TechnicianServiceWithExtendedDiagnostics (more detailed checks)
 * - TechnicianServiceWithRemoteNotification (sends alerts)
 * - TechnicianServiceWithEncryption (encrypts audit logs)
 * All would implement the same ITechnicianService contract.
 *
 * OOP - ENCAPSULATION:
 * - Implementation details of diagnostics are hidden
 * - Audit log formatting logic is hidden
 * - Database queries are encapsulated within this service
 * - Hardware management is delegated to HardwareService
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController depends on ITechnicianService interface, not this class.
 * Technician operations can be changed, improved, or replaced
 * without modifying ATMController.
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * This class is OPEN for extension: new diagnostic/hardware methods can be added.
 * This class is CLOSED for modification: if new features are needed,
 * we extend or add new methods, not modify existing ones.
 *
 * Version 2.0 ENHANCEMENTS:
 * - Hardware status display (cash, ink, paper levels)
 * - Cash replenishment with technician input
 * - Ink refill management
 * - Paper refill management
 * - Hardware version upgrade
 * - Software version upgrade
 * - Firmware version upgrade
 * - Enhanced diagnostics with hardware details
 *
 * Benefits:
 * - Clear focus: only technician operations
 * - Role-based access control (kept separate from customer operations)
 * - Hardware management integrated with diagnostics
 * - Easy to extend with new diagnostic or hardware features
 * - Changes don't affect customer service or controller
 * - Only one instance in memory = efficient resource usage
 */
public class TechnicianServiceImpl implements ITechnicianService {

    // SINGLETON INSTANCE - Static reference to the single instance
    private static TechnicianServiceImpl instance;
    
    // PRIVATE CONSTRUCTOR - Prevents instantiation from outside
    private TechnicianServiceImpl() {}
    
    /**
     * SINGLETON GETTER - Thread-safe lazy initialization
     * Returns the same instance every time getInstance() is called.
     */
    public static TechnicianServiceImpl getInstance() {
        if (instance == null) {
            synchronized (TechnicianServiceImpl.class) {
                if (instance == null) {
                    instance = new TechnicianServiceImpl();
                }
            }
        }
        return instance;
    }

    /**
     * OOP - POLYMORPHISM:
     * This method implements the contract from ITechnicianService.
     * Different implementations could provide different diagnostic strategies.
     * 
     * Version 2.0 ENHANCEMENT:
     * Now delegates to HardwareService for comprehensive hardware diagnostics
     */
    @Override
    public void runDiagnostics() {
        // VERSION 2.0: Enhanced diagnostics using HardwareService
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        System.out.println(hardwareService.runDiagnostics());
    }

    /**
     * OOP - POLYMORPHISM:
     * This method implements the contract from ITechnicianService.
     * Different implementations could provide different logging strategies.
     *
     * SRP - SINGLE RESPONSIBILITY:
     * This method's sole responsibility: display audit logs.
     * How logs are retrieved, formatted, or stored can change without
     * affecting the controller or other services.
     *
     * OOP - ENCAPSULATION:
     * Hibernate queries are hidden inside this method.
     * Log formatting details are hidden.
     * Callers don't need to know HOW logs are retrieved from the database.
     */
    @Override
    public void viewTransactionLogs() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Query the database through Hibernate (encapsulated)
            List<TransactionRecord> logs = session.createQuery(
                    "FROM TransactionRecord ORDER BY timestamp DESC", 
                    TransactionRecord.class)
                    .setMaxResults(10)
                    .list();

            System.out.println("\n[AUDIT LOGS - NO PRIVATE BALANCES SHOWN]");
            
            // Format and display logs (encapsulated)
            for (TransactionRecord log : logs) {
                System.out.println(
                    log.getTimestamp() + " | " + 
                    log.getAccount().getUser().getFullName() + " | " + 
                    log.getType() + " | €" + 
                    log.getAmount()
                );
            }
        }
        // Resource is automatically closed due to try-with-resources
    }
    
    // ========== VERSION 2.0: NEW HARDWARE MANAGEMENT METHODS ==========
    
    /**
     * VERSION 2.0: Replenish ATM Cash
     * 
     * ENCAPSULATION: Hardware details are hidden
     * Technician only needs to provide cash amounts
     * 
     * Displays:
     * - Current cash levels (5, 10, 20, 50, 100 euro notes)
     * - Total cash available
     * - Prompts technician to add cash
     * 
     * @param scanner Input device for technician interaction
     */
    public void replenishCash(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      ATM CASH REPLENISHMENT        ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ CURRENT CASH LEVELS:               ║");
        System.out.println(String.format("║   5€  notes: %-23d║", hardware.getCash5()));
        System.out.println(String.format("║   10€ notes: %-23d║", hardware.getCash10()));
        System.out.println(String.format("║   20€ notes: %-23d║", hardware.getCash20()));
        System.out.println(String.format("║   50€ notes: %-23d║", hardware.getCash50()));
        System.out.println(String.format("║   100€ notes: %-22d║", hardware.getCash100()));
        System.out.println(String.format("║ TOTAL CASH: %.2f€%-20.0f║", hardware.getTotalCashAmount(), 
                hardware.getTotalCashAmount()));
        System.out.println("╠════════════════════════════════════╣");
        
        System.out.print("║ Add 5€ notes (0 to skip): ");
        int add5 = parseInput(scanner, 0);
        
        System.out.print("║ Add 10€ notes (0 to skip): ");
        int add10 = parseInput(scanner, 0);
        
        System.out.print("║ Add 20€ notes (0 to skip): ");
        int add20 = parseInput(scanner, 0);
        
        System.out.print("║ Add 50€ notes (0 to skip): ");
        int add50 = parseInput(scanner, 0);
        
        System.out.print("║ Add 100€ notes (0 to skip): ");
        int add100 = parseInput(scanner, 0);
        
        System.out.println("╚════════════════════════════════════╝");
        
        // ENCAPSULATION: Delegate to HardwareService
        hardwareService.refillCash(add5, add10, add20, add50, add100);
    }
    
    /**
     * VERSION 2.0: Refill Ink
     * 
     * ENCAPSULATION: Hardware details are hidden
     * 
     * Displays:
     * - Current ink level (percentage)
     * - Prompts technician for new ink level
     * 
     * @param scanner Input device for technician interaction
     */
    public void refillInk(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║         INK REFILL                 ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ Current Ink Level: %d%%%21s║", hardware.getInkLevel(), ""));
        System.out.println("╠════════════════════════════════════╣");
        System.out.print("║ Set new ink level (0-100%): ");
        int newLevel = parseInput(scanner, 0, 100);
        System.out.println("╚════════════════════════════════════╝");
        
        // ENCAPSULATION: Delegate to HardwareService
        hardwareService.refillInk(newLevel);
    }
    
    /**
     * VERSION 2.0: Refill Paper
     * 
     * ENCAPSULATION: Hardware details are hidden
     * 
     * Displays:
     * - Current paper level (sheets)
     * - Prompts technician for new paper amount
     * 
     * @param scanner Input device for technician interaction
     */
    public void refillPaper(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║        PAPER REFILL                ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ Current Paper Level: %d sheets%13s║", hardware.getPaperLevel(), ""));
        System.out.println("╠════════════════════════════════════╣");
        System.out.print("║ Sheets to add: ");
        int sheetsToAdd = parseInput(scanner, 0);
        System.out.println("╚════════════════════════════════════╝");
        
        // ENCAPSULATION: Delegate to HardwareService
        hardwareService.refillPaper(sheetsToAdd);
    }
    
    /**
     * VERSION 2.0: Upgrade Hardware
     * 
     * @param scanner Input device for technician interaction
     */
    public void upgradeHardware(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      HARDWARE UPGRADE              ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ Current Version: %s%-20s║", hardware.getHardwareVersion(), ""));
        System.out.println("╠════════════════════════════════════╣");
        System.out.print("║ Enter new hardware version (e.g., 2.1.0): ");
        String newVersion = scanner.nextLine().trim();
        System.out.println("╚════════════════════════════════════╝");
        
        if (!newVersion.isEmpty()) {
            hardwareService.upgradeHardware(newVersion);
        } else {
            System.out.println("❌ Upgrade cancelled - no version provided");
        }
    }
    
    /**
     * VERSION 2.0: Upgrade Software
     * 
     * @param scanner Input device for technician interaction
     */
    public void upgradeSoftware(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      SOFTWARE UPGRADE              ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ Current Version: %s%-20s║", hardware.getSoftwareVersion(), ""));
        System.out.println("╠════════════════════════════════════╣");
        System.out.print("║ Enter new software version (e.g., 1.1.0): ");
        String newVersion = scanner.nextLine().trim();
        System.out.println("╚════════════════════════════════════╝");
        
        if (!newVersion.isEmpty()) {
            hardwareService.upgradeSoftware(newVersion);
        } else {
            System.out.println("❌ Upgrade cancelled - no version provided");
        }
    }
    
    /**
     * VERSION 2.0: Upgrade Firmware
     * 
     * @param scanner Input device for technician interaction
     */
    public void upgradeFirmware(Scanner scanner) {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║      FIRMWARE UPGRADE              ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ Current Version: %s%-20s║", hardware.getFirmwareVersion(), ""));
        System.out.println("╠════════════════════════════════════╣");
        System.out.print("║ Enter new firmware version (e.g., 1.5.0): ");
        String newVersion = scanner.nextLine().trim();
        System.out.println("╚════════════════════════════════════╝");
        
        if (!newVersion.isEmpty()) {
            hardwareService.upgradeFirmware(newVersion);
        } else {
            System.out.println("❌ Upgrade cancelled - no version provided");
        }
    }
    
    // ========== HELPER METHODS ==========
    
    /**
     * ENCAPSULATION: Private helper for parsing integer input
     * Allows retrying if input is invalid
     */
    private int parseInput(Scanner scanner, int defaultValue) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * ENCAPSULATION: Private helper for parsing integer input with range validation
     */
    private int parseInput(Scanner scanner, int min, int max) {
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            if (value >= min && value <= max) {
                return value;
            } else {
                System.out.println("❌ Value out of range (" + min + "-" + max + ")");
                return min;
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input");
            return min;
        }
    }
}
