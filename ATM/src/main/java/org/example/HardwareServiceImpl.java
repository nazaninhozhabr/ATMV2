package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * HARDWARE SERVICE IMPLEMENTATION - Version 2.0
 * 
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: ATM hardware management logic changes
 * - It does NOT handle customer banking (that's CustomerServiceImpl)
 * - It does NOT handle authentication (that's AuthenticationService)
 * - It ONLY manages ATM hardware state (cash, ink, paper, versions)
 *
 * SINGLETON PATTERN:
 * Only ONE instance of HardwareServiceImpl exists throughout the application.
 * - Private constructor prevents external instantiation
 * - Static getInstance() provides access to the single instance
 * - Lazy initialization: created only when first accessed
 * - Thread-safe implementation using synchronized block
 * This ensures all parts of the application share the same hardware state.
 *
 * IMPLEMENTS IHardwareService:
 * By implementing the interface, this class provides the concrete implementation
 * of hardware management operations.
 * 
 * OOP - POLYMORPHISM:
 * This class is a polymorphic implementation of IHardwareService.
 * Future implementations could provide:
 * - HardwareServiceWithCache (caches hardware state for performance)
 * - HardwareServiceWithRemoteMonitoring (sends alerts when supplies low)
 * - HardwareServiceWithEncryption (encrypts cash data)
 * All would implement the same IHardwareService contract.
 *
 * OOP - ENCAPSULATION:
 * - Private helper methods hide implementation details
 * - Hibernate session management is encapsulated
 * - Database transaction logic is hidden from callers
 * - Only public methods from interface are exposed
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController, CustomerServiceImpl, and TechnicianServiceImpl depend on 
 * IHardwareService interface, not on this concrete class.
 * This loose coupling allows changing the implementation without affecting other code.
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * - OPEN for extension: new hardware operations can be added
 * - CLOSED for modification: existing operations aren't changed
 * When adding new hardware features, only add new methods, don't modify existing ones.
 *
 * KEY FEATURES FOR VERSION 2.0:
 * - Cash management: Track and manage cash denominations
 * - Consumable management: Ink and paper levels with automatic reduction
 * - Version tracking: Hardware, software, firmware versions
 * - Diagnostics: Check hardware health
 * - Upgrades: Support hardware/software/firmware upgrades
 *
 * Benefits:
 * - Clear focus: only hardware concerns
 * - Hardware state is centralized in one service
 * - Easy to extend with new hardware features
 * - Changes don't affect customer or technician operations
 * - Only one instance in memory = efficient resource usage
 * - Consistent hardware state across all operations
 */
public class HardwareServiceImpl implements IHardwareService {
    
    // SINGLETON INSTANCE - Static reference to the single instance
    private static HardwareServiceImpl instance;
    
    // PRIVATE CONSTRUCTOR - Prevents instantiation from outside
    private HardwareServiceImpl() {}
    
    /**
     * SINGLETON GETTER - Thread-safe lazy initialization
     * Returns the same instance every time getInstance() is called.
     * Double-checked locking ensures thread safety.
     */
    public static HardwareServiceImpl getInstance() {
        if (instance == null) {
            synchronized (HardwareServiceImpl.class) {
                if (instance == null) {
                    instance = new HardwareServiceImpl();
                }
            }
        }
        return instance;
    }
    
    /**
     * Get current hardware state from database
     * 
     * OOP - ENCAPSULATION: Hides database query implementation
     * Returns the ATMHardware entity representing current ATM state
     */
    @Override
    public ATMHardware getHardwareStatus() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Assuming there's only one ATM hardware record (id = 1)
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware == null) {
                throw new RuntimeException("ATM Hardware not configured. Please initialize database.");
            }
            
            return hardware;
        } catch (Exception e) {
            System.err.println("ERROR: Failed to get hardware status - " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Check if ATM has enough cash for withdrawal
     * 
     * @param amount Amount requested by customer
     * @return true if ATM has enough cash, false otherwise
     */
    @Override
    public boolean hasEnoughCash(double amount) {
        ATMHardware hardware = getHardwareStatus();
        return hardware.hasEnoughCash(amount);
    }
    
    /**
     * Check if ATM can print receipt
     * Requires both ink and paper to be available
     * 
     * @return true if ink > 0 AND paper > 0
     */
    @Override
    public boolean canPrintReceipt() {
        ATMHardware hardware = getHardwareStatus();
        return hardware.canPrintReceipt();
    }
    
    /**
     * Consume receipt supplies after transaction
     * Called after each transaction to reduce ink and paper
     * 
     * Version 2.0 Change:
     * - Ink: reduced by 5% per transaction
     * - Paper: reduced by 5 sheets per transaction
     * 
     * This ensures consumables are tracked accurately.
     */
    @Override
    public void consumeReceiptSupplies() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // Get current hardware state
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null && hardware.canPrintReceipt()) {
                // Version 2.0: Reduce by 5 each
                int newInk = Math.max(0, hardware.getInkLevel() - 5);
                int newPaper = Math.max(0, hardware.getPaperLevel() - 5);
                
                hardware.setInkLevel(newInk);
                hardware.setPaperLevel(newPaper);
                
                // Log the reduction
                System.out.println("✓ Receipt printed - Ink: " + newInk + "%, Paper: " + newPaper + " sheets");
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to consume receipt supplies - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Refill cash in ATM
     * 
     * @param cash5 New count of 5 euro notes
     * @param cash10 New count of 10 euro notes
     * @param cash20 New count of 20 euro notes
     * @param cash50 New count of 50 euro notes
     * @param cash100 New count of 100 euro notes
     */
    @Override
    public void refillCash(int cash5, int cash10, int cash20, int cash50, int cash100) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                // Add to existing cash (replenishment, not replacement)
                hardware.setCash5(hardware.getCash5() + cash5);
                hardware.setCash10(hardware.getCash10() + cash10);
                hardware.setCash20(hardware.getCash20() + cash20);
                hardware.setCash50(hardware.getCash50() + cash50);
                hardware.setCash100(hardware.getCash100() + cash100);
                
                double totalAdded = (cash5 * 5) + (cash10 * 10) + (cash20 * 20) + 
                                   (cash50 * 50) + (cash100 * 100);
                
                System.out.println("✓ Cash refilled successfully!");
                System.out.println("  Added: " + totalAdded + " euros");
                System.out.println("  New Total Cash: " + hardware.getTotalCashAmount() + " euros");
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to refill cash - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Refill ink in ATM
     * 
     * @param amount New ink level (0-100 percentage)
     */
    @Override
    public void refillInk(int amount) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                if (amount < 0 || amount > 100) {
                    throw new IllegalArgumentException("Ink level must be between 0 and 100");
                }
                
                int oldLevel = hardware.getInkLevel();
                hardware.setInkLevel(amount);
                
                System.out.println("✓ Ink refilled successfully!");
                System.out.println("  Old Level: " + oldLevel + "%");
                System.out.println("  New Level: " + amount + "%");
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to refill ink - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Refill paper in ATM
     * 
     * @param sheets Number of sheets to add
     */
    @Override
    public void refillPaper(int sheets) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                if (sheets < 0) {
                    throw new IllegalArgumentException("Cannot add negative sheets");
                }
                
                int oldLevel = hardware.getPaperLevel();
                hardware.setPaperLevel(oldLevel + sheets);
                
                System.out.println("✓ Paper refilled successfully!");
                System.out.println("  Added: " + sheets + " sheets");
                System.out.println("  New Total: " + hardware.getPaperLevel() + " sheets");
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to refill paper - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Upgrade hardware version
     * 
     * @param newVersion New hardware version (e.g., "2.1.0")
     */
    @Override
    public void upgradeHardware(String newVersion) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                String oldVersion = hardware.getHardwareVersion();
                hardware.setHardwareVersion(newVersion);
                
                System.out.println("✓ Hardware upgraded successfully!");
                System.out.println("  Old Version: " + oldVersion);
                System.out.println("  New Version: " + newVersion);
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to upgrade hardware - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Upgrade software version
     * 
     * @param newVersion New software version (e.g., "1.1.0")
     */
    @Override
    public void upgradeSoftware(String newVersion) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                String oldVersion = hardware.getSoftwareVersion();
                hardware.setSoftwareVersion(newVersion);
                
                System.out.println("✓ Software upgraded successfully!");
                System.out.println("  Old Version: " + oldVersion);
                System.out.println("  New Version: " + newVersion);
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to upgrade software - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * TECHNICIAN OPERATION: Upgrade firmware version
     * 
     * @param newVersion New firmware version (e.g., "1.5.0")
     */
    @Override
    public void upgradeFirmware(String newVersion) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            ATMHardware hardware = session.get(ATMHardware.class, 1);
            
            if (hardware != null) {
                String oldVersion = hardware.getFirmwareVersion();
                hardware.setFirmwareVersion(newVersion);
                
                System.out.println("✓ Firmware upgraded successfully!");
                System.out.println("  Old Version: " + oldVersion);
                System.out.println("  New Version: " + newVersion);
                
                session.merge(hardware);
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("ERROR: Failed to upgrade firmware - " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
    
    /**
     * Run hardware diagnostics
     * Returns diagnostic report showing:
     * - Cash levels
     * - Consumable levels
     * - Software versions
     * 
     * @return Diagnostic report as formatted string
     */
    @Override
    public String runDiagnostics() {
        try {
            ATMHardware hardware = getHardwareStatus();
            
            StringBuilder report = new StringBuilder();
            report.append("\n╔════════════════════════════════════════╗\n");
            report.append("║        ATM HARDWARE DIAGNOSTICS        ║\n");
            report.append("╠════════════════════════════════════════╣\n");
            report.append("║ CASH RESERVES:                         ║\n");
            report.append(String.format("║   5€ Notes: %-27d║\n", hardware.getCash5()));
            report.append(String.format("║   10€ Notes: %-26d║\n", hardware.getCash10()));
            report.append(String.format("║   20€ Notes: %-26d║\n", hardware.getCash20()));
            report.append(String.format("║   50€ Notes: %-26d║\n", hardware.getCash50()));
            report.append(String.format("║   100€ Notes: %-25d║\n", hardware.getCash100()));
            report.append(String.format("║   TOTAL: %.2f€%-28.0f║\n", 
                    hardware.getTotalCashAmount(), hardware.getTotalCashAmount()));
            
            report.append("║                                        ║\n");
            report.append("║ CONSUMABLES:                           ║\n");
            report.append(String.format("║   Ink Level: %d%%%31s║\n", hardware.getInkLevel(), ""));
            report.append(String.format("║   Paper: %d sheets%22s║\n", hardware.getPaperLevel(), ""));
            
            report.append("║                                        ║\n");
            report.append("║ VERSIONS:                              ║\n");
            report.append(String.format("║   Hardware: %s%-27s║\n", hardware.getHardwareVersion(), ""));
            report.append(String.format("║   Software: %s%-27s║\n", hardware.getSoftwareVersion(), ""));
            report.append(String.format("║   Firmware: %s%-27s║\n", hardware.getFirmwareVersion(), ""));
            
            report.append("╚════════════════════════════════════════╝\n");
            
            return report.toString();
        } catch (Exception e) {
            return "ERROR: Failed to run diagnostics - " + e.getMessage();
        }
    }
    
    /**
     * ALARM SYSTEM: Check if ink is running low
     * Threshold: ink <= 20%
     * 
     * @return true if ink is at critical/low level
     */
    @Override
    public boolean isInkLow() {
        ATMHardware hardware = getHardwareStatus();
        return hardware.getInkLevel() <= 20;
    }
    
    /**
     * ALARM SYSTEM: Check if paper is running low
     * Threshold: paper <= 10 sheets
     * 
     * @return true if paper is at critical/low level
     */
    @Override
    public boolean isPaperLow() {
        ATMHardware hardware = getHardwareStatus();
        return hardware.getPaperLevel() <= 10;
    }
    
    /**
     * ALARM SYSTEM: Check if ATM cash is running low
     * Threshold: total cash <= 1000 euros
     * 
     * @return true if ATM cash is at critical/low level
     */
    @Override
    public boolean isCashLow() {
        ATMHardware hardware = getHardwareStatus();
        return hardware.getTotalCashAmount() <= 1000;
    }
}
