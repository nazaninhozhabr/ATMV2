package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.time.LocalDateTime;

/**
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: customer banking logic.
 * It handles ONLY customer operations (balance, deposit, withdraw, transfer).
 * Technician operations are NOT here - they're in TechnicianServiceImpl.
 * Previously mixed together, now separated.
 *
 * IMPLEMENTS ICustomerService:
 * By implementing the ICustomerService interface, this class provides
 * a concrete implementation of the customer banking contract.
 * 
 * SINGLETON PATTERN:
 * Only ONE instance of CustomerServiceImpl exists throughout the application.
 * - Private constructor prevents external instantiation
 * - Static getInstance() provides access to the single instance
 * - Lazy initialization: created only when first accessed
 * - Thread-safe implementation ensures correct behavior
 *
 * OOP - POLYMORPHISM:
 * This class is a polymorphic implementation of ICustomerService.
 * Future implementations could provide different strategies:
 * - CustomerServiceWithCache (adds caching)
 * - CustomerServiceWithAudit (adds detailed logging)
 * - CustomerServiceWithFraudDetection (adds fraud checks)
 * All would implement the same ICustomerService contract.
 *
 * OOP - ENCAPSULATION:
 * - Private helper methods (process, logAction) hide implementation details
 * - Hibernate transactions are encapsulated (caller doesn't manage them)
 * - Database queries are hidden inside this service
 * - Hardware checks are delegated to HardwareService
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController depends on ICustomerService interface, not this class.
 * If we want to add caching or change the implementation, we can do so
 * without modifying ATMController.
 * 
 * Version 2.0 ENHANCEMENTS:
 * - Hardware checks: Verify cash/supplies before transactions
 * - Receipt printing: Generate receipts for all transactions
 * - Supply consumption: Automatic reduction of ink/paper after receipts
 * - Partial withdrawal: If ATM doesn't have exact amount, offer partial
 * - Alarm notifications: Alert customer if ATM can't print receipt or provide cash
 *
 * Benefits:
 * - Clear focus: this class only handles customer banking
 * - Hardware-aware: Checks available resources before transactions
 * - Receipt integration: Automatic receipt printing with supply tracking
 * - Easy to test (mock the database interactions)
 * - Easy to extend (add new strategies)
 * - Changes don't ripple through the codebase
 * - Only one instance in memory = efficient resource usage
 */
public class CustomerServiceImpl implements ICustomerService {

    // SINGLETON INSTANCE - Static reference to the single instance
    private static CustomerServiceImpl instance;
    
    // PRIVATE CONSTRUCTOR - Prevents instantiation from outside
    private CustomerServiceImpl() {}
    
    /**
     * SINGLETON GETTER - Thread-safe lazy initialization
     * Returns the same instance every time getInstance() is called.
     */
    public static CustomerServiceImpl getInstance() {
        if (instance == null) {
            synchronized (CustomerServiceImpl.class) {
                if (instance == null) {
                    instance = new CustomerServiceImpl();
                }
            }
        }
        return instance;
    }

    /**
     * OOP - ENCAPSULATION:
     * This public method is the interface; implementation details are hidden.
     */
    @Override
    public void checkBalance(int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account acc = session.createQuery("FROM Account WHERE user.id = :uid", Account.class)
                    .setParameter("uid", userId).uniqueResult();
            if (acc != null) {
                System.out.println("\n>>> CURRENT BALANCE: $" + acc.getBalance());
            }
        }
    }

    @Override
    public void deposit(int userId, double amount) {
        process(userId, amount, "DEPOSIT");
    }

    @Override
    public void withdraw(int userId, double amount) {
        // VERSION 2.0: Check hardware before processing withdrawal
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        ATMHardware hardware = hardwareService.getHardwareStatus();
        
        // Check 1: DENOMINATION ACCURACY - Can we dispense the EXACT requested amount?
        // This is the PRIMARY check - we must be able to make exactly what customer asks for
        if (!hardware.canMakeDenominations(amount)) {
            // Cannot make exact amount - this is a HARD REJECTION
            // We do NOT offer partial here because:
            // 1. Customer requested specific amount for a reason
            // 2. Giving them more could violate banking policies
            // 3. Giving them less is not what they asked for
            ReceiptService.printInsufficientCashNotice(amount, hardware.getTotalCashAmount());
            ReceiptService.printFailedTransactionNotice("Cannot dispense exact amount - denomination mismatch");
            return;
        }
        
        // Check 2: Verify customer has enough balance
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Account account = session.createQuery("FROM Account WHERE user.id = :uid", Account.class)
                    .setParameter("uid", userId).uniqueResult();
            
            if (account == null || account.getBalance() < amount) {
                ReceiptService.printFailedTransactionNotice("Insufficient balance in your account");
                return;
            }
        } catch (Exception e) {
            System.err.println("ERROR: Failed to verify balance - " + e.getMessage());
            ReceiptService.printFailedTransactionNotice("System error checking balance");
            return;
        }
        
        // Check 3: ALARM SYSTEM - Warn customer if resources are low
        ATMController atmController = ATMController.getInstance();
        if (!atmController.promptAlarmContinue()) {
            // Customer chose not to continue
            return;
        }
        
        // Receipt availability: customer decides whether to proceed without a receipt
        if (!hardwareService.canPrintReceipt()) {
            ReceiptService.printInsufficientSuppliesNotice();
            if (!atmController.promptAlarmContinue()) {
                return;
            }
        }
        
        // All checks passed - process withdrawal for EXACT requested amount
        process(userId, amount, "WITHDRAW");
    }

    @Override
    public void transfer(int fromUserId, String targetCard, double amount) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            User user = session.get(User.class, fromUserId);
            Account source = session.createQuery("FROM Account WHERE user.id = :uid", Account.class)
                    .setParameter("uid", fromUserId).uniqueResult();
            Account dest = session.createQuery("FROM Account WHERE user.cardNumber = :c", Account.class)
                    .setParameter("c", targetCard).uniqueResult();

            if (dest != null && source != null && source.getBalance() >= amount) {
                // VERSION 2.0: Hardware availability check (non-blocking for receipts)
                IHardwareService hardwareService = HardwareServiceImpl.getInstance();
                
                // Check 3: ALARM SYSTEM - Warn customer if resources are low
                ATMController atmController = ATMController.getInstance();
                if (!atmController.promptAlarmContinue()) {
                    // Customer chose not to continue
                    tx.rollback();
                    return;
                }
                
                // Receipt availability: customer decides whether to proceed without a receipt
                if (!hardwareService.canPrintReceipt()) {
                    ReceiptService.printInsufficientSuppliesNotice();
                    if (!atmController.promptAlarmContinue()) {
                        tx.rollback();
                        return;
                    }
                }
                
                source.setBalance(source.getBalance() - amount);
                dest.setBalance(dest.getBalance() + amount);
                session.merge(source);
                session.merge(dest);

                logAction(session, source, "TRANSFER OUT", amount);
                logAction(session, dest, "TRANSFER IN", amount);
                
                // VERSION 2.0: No ATM cash update for transfer (money stays in system)
                // But receipt is printed and supplies are consumed
                
                tx.commit();
                
                // VERSION 2.0: Print receipt and consume supplies after transfer
                try {
                    ReceiptService.printTransactionReceipt("TRANSFER", source, user, amount, source.getBalance());
                    System.out.println("✅ Transfer Successful!");
                } catch (Exception receiptException) {
                    System.err.println("⚠️  WARNING: Receipt printing failed: " + receiptException.getMessage());
                    System.out.println("✅ Transfer Successful! (Receipt unavailable)");
                }
            } else {
                System.out.println("❌ Transfer Failed: Check balance or target card.");
                tx.rollback();
            }
        } catch (Exception e) { 
            try {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
            } catch (Exception rollbackException) {
                // Already rolled back
            }
            System.err.println("ERROR: Transfer failed - " + e.getMessage());
        }
    } 
        
    

    /**
     * OOP - ENCAPSULATION:
     * This is a PRIVATE helper method - hidden from callers.
     * It encapsulates the common logic between deposit and withdraw.
     * Implementation details are not exposed.
     *
     * SRP - SINGLE RESPONSIBILITY:
     * This method's sole responsibility: process transactions (deposit/withdraw).
     * It doesn't handle transfer logic, authentication, or UI.
     * 
     * Version 2.0 ENHANCEMENT:
     * - After successful transaction, print receipt
     * - Receipt printing automatically consumes ink and paper supplies
     * - Failed transactions do not consume supplies
     * - Proper error handling without rollback after commit
     */
    private void process(int userId, double amount, String type) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            User user = session.get(User.class, userId);
            Account acc = session.createQuery("FROM Account WHERE user.id = :uid", Account.class)
                    .setParameter("uid", userId).uniqueResult();

            if (acc != null) {
                if (type.equals("WITHDRAW") && acc.getBalance() < amount) {
                    System.out.println("❌ Insufficient funds in your account!");
                    ReceiptService.printFailedTransactionNotice("Insufficient account balance");
                    tx.rollback();
                    return;
                }
                
                // Update balance
                double newBalance = type.equals("DEPOSIT") 
                    ? acc.getBalance() + amount 
                    : acc.getBalance() - amount;
                    
                acc.setBalance(newBalance);
                session.merge(acc);
                logAction(session, acc, type, amount);
                
                // VERSION 2.0: Update ATM hardware cash levels for persistence
                // BEFORE committing - ATM cash must be updated atomically with account balance
                if (type.equals("DEPOSIT")) {
                    // Customer deposited cash - ADD to ATM
                    updateATMCash(session, amount, true);
                } else if (type.equals("WITHDRAW")) {
                    // Customer withdrew cash - SUBTRACT from ATM
                    updateATMCash(session, amount, false);
                }
                
                tx.commit();
                
                // VERSION 2.0: Print receipt and consume supplies
                // OUTSIDE transaction - don't rollback if receipt fails
                try {
                    ReceiptService.printTransactionReceipt(type, acc, user, amount, newBalance);
                    System.out.println("✅ " + type + " successful!");
                } catch (Exception receiptException) {
                    // Receipt printing failed, but transaction already committed
                    System.err.println("⚠️  WARNING: Receipt printing failed: " + receiptException.getMessage());
                    System.out.println("✅ " + type + " successful! (Receipt unavailable)");
                }
            }
        } catch (Exception e) { 
            // Only rollback if transaction hasn't been committed yet
            try {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
            } catch (Exception rollbackException) {
                // Transaction already committed - that's OK
            }
            System.err.println("ERROR: Transaction failed - " + e.getMessage());
        }
    }

    /**
     * VERSION 2.0 - DATABASE PERSISTENCE:
     * Update ATM hardware cash levels to reflect customer transactions.
     * 
     * CRITICAL FOR PERSISTENCE:
     * When a customer deposits/withdraws cash, the ATM physical cash must be updated
     * in the database. This ensures:
     * - Technician sees accurate cash levels
     * - Next customer sees correct ATM cash availability
     * - System maintains consistency (Account balance + ATM cash = total)
     *
     * OOP - ENCAPSULATION:
     * Cash update logic is encapsulated here, not scattered in transaction code.
     * Callers don't need to know HOW cash is updated, just THAT it is.
     *
     * SRP - SINGLE RESPONSIBILITY:
     * This method's sole responsibility: update ATM cash levels after transactions.
     * It doesn't handle account balance, receipts, or logging.
     *
     * DIP - DEPENDENCY INVERSION:
     * Uses Session interface (Hibernate abstraction), not implementation details.
     *
     * @param session The current Hibernate session (must be active transaction)
     * @param amount The cash amount to add/remove
     * @param isDeposit true = add cash to ATM (customer depositing), false = remove cash (customer withdrawing)
     */
    private void updateATMCash(Session session, double amount, boolean isDeposit) {
        try {
            // Get the ATM hardware record (id=1 for single ATM system)
            ATMHardware hardware = session.createQuery("FROM ATMHardware WHERE id = 1", ATMHardware.class)
                    .uniqueResult();
            
            if (hardware == null) {
                System.err.println("⚠️  WARNING: ATM hardware record not found. Cash levels not updated.");
                return;
            }
            
            // Calculate how much cash to add/remove and to which denominations
            // Simple strategy: use 100€ notes first, then 50€, etc.
            int amount_int = (int) amount;
            
            if (isDeposit) {
                // DEPOSIT: Add cash to ATM (customer depositing)
                // Assume customer deposits in 100€ notes (simplification)
                int notes_100 = amount_int / 100;
                int remainder = amount_int % 100;
                
                hardware.setCash100(hardware.getCash100() + notes_100);
                if (remainder >= 50) {
                    hardware.setCash50(hardware.getCash50() + 1);
                    remainder -= 50;
                }
                if (remainder >= 20) {
                    hardware.setCash20(hardware.getCash20() + (remainder / 20));
                    remainder = remainder % 20;
                }
                if (remainder >= 10) {
                    hardware.setCash10(hardware.getCash10() + (remainder / 10));
                    remainder = remainder % 10;
                }
                if (remainder >= 5) {
                    hardware.setCash5(hardware.getCash5() + 1);
                }
                
            } else {
                // WITHDRAW: Remove cash from ATM (customer withdrawing)
                // Use greedy algorithm: largest denominations first
                int amount_remaining = amount_int;
                
                // Use 100€ notes
                int use_100 = Math.min(amount_remaining / 100, hardware.getCash100());
                hardware.setCash100(hardware.getCash100() - use_100);
                amount_remaining -= use_100 * 100;
                
                // Use 50€ notes
                int use_50 = Math.min(amount_remaining / 50, hardware.getCash50());
                hardware.setCash50(hardware.getCash50() - use_50);
                amount_remaining -= use_50 * 50;
                
                // Use 20€ notes
                int use_20 = Math.min(amount_remaining / 20, hardware.getCash20());
                hardware.setCash20(hardware.getCash20() - use_20);
                amount_remaining -= use_20 * 20;
                
                // Use 10€ notes
                int use_10 = Math.min(amount_remaining / 10, hardware.getCash10());
                hardware.setCash10(hardware.getCash10() - use_10);
                amount_remaining -= use_10 * 10;
                
                // Use 5€ notes
                int use_5 = Math.min(amount_remaining / 5, hardware.getCash5());
                hardware.setCash5(hardware.getCash5() - use_5);
            }
            
            // Save updated hardware to database
            session.merge(hardware);
            
        } catch (Exception e) {
            System.err.println("⚠️  WARNING: Failed to update ATM cash levels: " + e.getMessage());
            // Don't fail the transaction - cash update is secondary to account balance
        }
    }

    /**
     * OOP - ENCAPSULATION:
     * This PRIVATE method handles transaction logging.
     * Logging details are hidden from callers.
     * If we want to change how transactions are logged, we only modify here.
     *
     * SRP - SINGLE RESPONSIBILITY:
     * This method's sole responsibility: log a transaction.
     * It doesn't handle balance updates, transfers, or other concerns.
     */
    private void logAction(Session session, Account acc, String type, double amount) {
        TransactionRecord log = new TransactionRecord();
        log.setAccount(acc);
        log.setType(type);
        log.setAmount(amount);
        log.setTimestamp(LocalDateTime.now());
        session.persist(log);
    }
}
