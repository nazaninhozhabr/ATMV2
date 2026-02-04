package org.example;

import java.util.Scanner;

/**
 * ============================================================================
 * SOLID PRINCIPLES APPLIED IN THIS CLASS
 * ============================================================================
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * The most important principle applied here:
 * - ATMController depends on INTERFACES (IUserService, ICustomerService, ITechnicianService)
 * - NOT on concrete implementations (AuthenticationService, CustomerServiceImpl, etc.)
 * - High-level module (controller) doesn't depend on low-level modules (services)
 * - Both depend on abstractions (interfaces)
 * - This means: services can be changed/replaced without modifying this controller
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * - This class is CLOSED for modification: new roles/services don't require changes here
 * - This class is OPEN for extension: new role menus can be added via showMenuForRole()
 * - Example: Adding MANAGER role just requires implementing IManagerService + adding a case
 *           No changes needed to existing authentication or customer logic
 *
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * - ATMController is responsible for ONE thing: orchestrating user flows
 * - It DOES NOT handle: authentication (delegated to IUserService)
 * - It DOES NOT handle: banking operations (delegated to ICustomerService)
 * - It DOES NOT handle: diagnostics (delegated to ITechnicianService)
 * - It ONLY handles: menu display and flow control
 * - Reason to change: only if ATM user interface/flow changes, not business logic
 *
 * INTERFACE SEGREGATION PRINCIPLE (ISP):
 * - This class doesn't know about all banking methods when using ICustomerService
 * - It gets a segregated interface with ONLY the methods it needs
 * - Each service is focused: authentication, customer ops, technician ops
 *
 * ============================================================================
 * OOP PRINCIPLES APPLIED
 * ============================================================================
 *
 * POLYMORPHISM:
 * - userService could be AuthenticationService, LDAPAuthService, OAuthService, etc.
 * - customerService could be CustomerServiceImpl, CustomerServiceWithCache, etc.
 * - technicianService could be TechnicianServiceImpl, TechnicianServiceWithEncryption, etc.
 * - All are polymorphically treated through their interfaces
 *
 * ENCAPSULATION:
 * - Scanner, services, and loggedInUser are private (hidden from outside)
 * - Public methods provide controlled access to functionality
 * - Implementation details (like session management) are hidden in services
 *
 * ABSTRACTION:
 * - ATMController abstracts away HOW services work
 * - It just calls methods on interfaces without knowing implementation
 * - Services handle the complex details (Hibernate, authentication, etc.)
 *
 * INHERITANCE:
 * - Not heavily used here, but each service class inherits from Object
 * - Could use inheritance for common behaviors if needed in future
 *
 * ============================================================================
 */
public class ATMController {
    private static ATMController instance;
    private final Scanner scanner = new Scanner(System.in);
    
    // DEPENDENCY INJECTION:
    // These are INTERFACES, not concrete implementations.
    // This allows for easy testing, mocking, and changing implementations.
    private final IUserService userService;
    private final ICustomerService customerService;
    private final ITechnicianService technicianService;
    private User loggedInUser;

    /**
     * DEPENDENCY INJECTION in constructor:
     * Services are created as SINGLETON instances.
     * The first call to getInstance() creates all three services as singletons.
     * Subsequent calls reuse the same instances.
     *
     * SINGLETON PATTERN IN SERVICES:
     * Each service (AuthenticationService, CustomerServiceImpl, TechnicianServiceImpl)
     * is also a singleton - only ONE instance of each service exists.
     * This follows the Singleton pattern: ATMController is singleton + services are singleton.
     *
     * OOP - ENCAPSULATION:
     * Constructor is private (Singleton pattern) - controls object creation.
     * Services are final - immutable references, thread-safe.
     * Dependencies are initialized once and reused.
     */
    private ATMController() {
        // DIP - Depend on abstractions via interface references
        // But create singleton instances of the actual implementations
        this.userService = AuthenticationService.getInstance();
        this.customerService = CustomerServiceImpl.getInstance();
        this.technicianService = TechnicianServiceImpl.getInstance();
    }

    /**
     * SINGLETON PATTERN:
     * Ensures only one ATMController instance exists (single entry point to ATM).
     * Lazy initialization - instance created only when first requested.
     */
    public static ATMController getInstance() {
        if (instance == null) instance = new ATMController();
        return instance;
    }

    /**
     * SINGLE RESPONSIBILITY:
     * This method's responsibility: main menu loop
     * It delegates authentication and specific operations to services
     */
    public void start() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("      WELCOME TO GLOBAL BANK ATM    ");
            System.out.println("====================================");
            System.out.println(" [1] CUSTOMER LOGIN\n [2] TECHNICIAN LOGIN\n [3] EXIT");
            System.out.print("\nSelection > ");
            String choice = scanner.nextLine();
            if (choice.equals("3")) break;
            handleLogin(choice.equals("1") ? "CUSTOMER" : "TECHNICIAN");
        }
    }

    /**
     * SINGLE RESPONSIBILITY:
     * This method's responsibility: coordinate login process
     * - Get credentials from user
     * - Delegate authentication to IUserService (DIP)
     * - Route to appropriate menu based on role
     *
     * OOP - POLYMORPHISM:
     * Different IUserService implementations could use different auth methods
     * (LDAP, OAuth, database, etc.) but this method doesn't change
     */
    private void handleLogin(String role) {
        System.out.print("Enter ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        // DEPENDENCY INVERSION:
        // We call authenticate on the interface, not the concrete class
        // The actual implementation is hidden and can be changed
        loggedInUser = userService.authenticate(id, pin, role);

        if (loggedInUser != null) {
            System.out.println("\n✅ Login Success. Welcome " + loggedInUser.getFullName());
            showMenuForRole(role);
        } else {
            System.out.println("❌ Invalid credentials.");
        }
    }

    /**
     * OPEN/CLOSED PRINCIPLE:
     * This method demonstrates OCP beautifully.
     * To ADD a new role (e.g., MANAGER, ADMIN):
     * - Just add a new case here
     * - No changes needed to authentication, customer service, or technician service
     * - Create a new IManagerService interface and ManagerServiceImpl
     * - System is OPEN for extension without MODIFYING existing code
     *
     * POLYMORPHISM:
     * Different role types are handled polymorphically through their interfaces
     */
    private void showMenuForRole(String role) {
        if ("CUSTOMER".equals(role)) {
            showCustomerMenu();
        } else if ("TECHNICIAN".equals(role)) {
            showTechnicianMenu();
        }
        // Future: } else if ("MANAGER".equals(role)) { showManagerMenu(); }
    }

    /**
     * SINGLE RESPONSIBILITY:
     * This method's responsibility: display and handle customer menu
     * Business logic is delegated to ICustomerService (SRP)
     *
     * OOP - ENCAPSULATION:
     * Customer menu details are hidden here; other classes don't know about it
     * 
     * VERSION 2.0:
     * - Each transaction prompts user to continue or logout
     * - Clean exit points after each action
     */
    private void showCustomerMenu() {
        while (true) {
            System.out.println("\n--- CUSTOMER DASHBOARD ---");
            System.out.println("1. Balance | 2. Deposit | 3. Withdraw | 4. Transfer | 5. Logout");
            System.out.print("Action > ");
            String c = scanner.nextLine();
            if (c.equals("5")) break;

            try {
                // DEPENDENCY INVERSION:
                // We call methods on ICustomerService interface
                // The implementation (which uses Hibernate, manages transactions, etc.)
                // is completely hidden and can be changed
                switch (c) {
                    case "1" -> handleCheckBalance();
                    case "2" -> handleDeposit();
                    case "3" -> handleWithdraw();
                    case "4" -> handleTransfer();
                }
            } catch (RuntimeException e) {
                // Handle logout request from transaction handlers
                if ("EXIT_TO_LOGIN".equals(e.getMessage())) {
                    break;
                }
                throw e;
            }
        }
    }

    /**
     * SINGLE RESPONSIBILITY:
     * This method's responsibility: display and handle technician menu
     * Diagnostic and audit logic is delegated to ITechnicianService
     * Hardware management is delegated to HardwareService
     *
     * OOP - ENCAPSULATION:
     * Technician menu details are hidden here
     * Security concerns (who can access this menu) could be added here
     * 
     * Version 2.0 ENHANCEMENT:
     * - Added hardware management submenu
     * - Cash replenishment option
     * - Ink/paper refill options
     * - Version upgrade options
     */
    private void showTechnicianMenu() {
        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║    TECHNICIAN DASHBOARD (SECURE)   ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║ 1. Hardware Management             ║");
            System.out.println("║ 2. System Diagnostics              ║");
            System.out.println("║ 3. View Audit Logs                 ║");
            System.out.println("║ 4. Logout                          ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("Action > ");
            String c = scanner.nextLine();
            
            if (c.equals("4")) break;

            // DEPENDENCY INVERSION:
            // We call methods on ITechnicianService interface
            // Implementation details are hidden and can be changed
            switch (c) {
                case "1" -> showHardwareManagementMenu();
                case "2" -> technicianService.runDiagnostics();
                case "3" -> technicianService.viewTransactionLogs();
            }
        }
    }
    
    /**
     * VERSION 2.0: Hardware Management Submenu
     * 
     * Technician can:
     * - Replenish cash (view current stock, add notes)
     * - Refill ink (view current level, set new level)
     * - Refill paper (view current level, add sheets)
     * - Upgrade hardware/software/firmware versions
     * 
     * ENCAPSULATION: Hardware implementation details are hidden
     * DEPENDENCY INVERSION: Calls TechnicianServiceImpl methods
     */
    private void showHardwareManagementMenu() {
        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║   HARDWARE MANAGEMENT              ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║ 1. Replenish Cash                  ║");
            System.out.println("║ 2. Refill Ink                      ║");
            System.out.println("║ 3. Refill Paper                    ║");
            System.out.println("║ 4. Upgrade Hardware                ║");
            System.out.println("║ 5. Upgrade Software                ║");
            System.out.println("║ 6. Upgrade Firmware                ║");
            System.out.println("║ 7. Back to Main Menu               ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("Action > ");
            String c = scanner.nextLine();
            
            if (c.equals("7")) break;

            // VERSION 2.0: Cast to TechnicianServiceImpl to access new methods
            // This is acceptable here because ATMController needs to call
            // the new hardware management methods added in Version 2.0
            TechnicianServiceImpl techService = (TechnicianServiceImpl) technicianService;
            
            switch (c) {
                case "1" -> techService.replenishCash(scanner);
                case "2" -> techService.refillInk(scanner);
                case "3" -> techService.refillPaper(scanner);
                case "4" -> techService.upgradeHardware(scanner);
                case "5" -> techService.upgradeSoftware(scanner);
                case "6" -> techService.upgradeFirmware(scanner);
                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    /**
     * SINGLE RESPONSIBILITY:
     * These private handler methods extract individual operation logic.
     * Each method handles ONE customer action.
     * If customer flow changes, only these methods change.
     *
     * OOP - ENCAPSULATION:
     * Input validation logic is encapsulated here (try-catch)
     * User input handling is hidden from the service layer
     */
    private void handleCheckBalance() {
        customerService.checkBalance(loggedInUser.getId());
        promptContinueOrLogout();
    }

    private void handleDeposit() {
        System.out.print("Amount to Deposit: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            customerService.deposit(loggedInUser.getId(), amount);
            promptContinueOrLogout();
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid amount entered.");
            promptContinueOrLogout();
        }
    }

    private void handleWithdraw() {
        System.out.print("Amount to Withdraw: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            customerService.withdraw(loggedInUser.getId(), amount);
            promptContinueOrLogout();
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid amount entered.");
            promptContinueOrLogout();
        }
    }

    private void handleTransfer() {
        System.out.print("Enter Target Card Number: ");
        String target = scanner.nextLine();
        System.out.print("Amount to Transfer: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            customerService.transfer(loggedInUser.getId(), target, amount);
            promptContinueOrLogout();
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid amount entered.");
            promptContinueOrLogout();
        }
    }

    /**
     * VERSION 2.0 - USER EXPERIENCE:
     * After each transaction (success or failure), ask customer:
     * - Continue with more transactions? (back to customer menu)
     * - Exit and logout? (return to login screen)
     * 
     * This provides graceful flow and clear exit points.
     */
    private void promptContinueOrLogout() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println(String.format("║ %-34s ║", "CONTINUE OR LOGOUT?"));
        System.out.println("╠════════════════════════════════════╣");
        System.out.println(String.format("║ %-34s ║", "1. Continue (more transactions)"));
        System.out.println(String.format("║ %-34s ║", "2. Logout and Exit"));
        System.out.println("╚════════════════════════════════════╝");
        System.out.print("Choice > ");
        String choice = scanner.nextLine();
        
        if (choice.equals("2")) {
            System.out.println("✅ Thank you for using ATM. Goodbye!");
            loggedInUser = null;
            throw new RuntimeException("EXIT_TO_LOGIN");
        }
        // Choice "1" or any other input continues in customer menu
    }
    
    /**
     * ALARM SYSTEM: Prompt customer when resources are low
     * Checks for low ink, low paper, or low cash
     * Shows alarm and asks if customer wants to continue with transaction
     * 
     * @return true if customer wants to continue, false to cancel
     */
    public boolean promptAlarmContinue() {
        IHardwareService hardwareService = HardwareServiceImpl.getInstance();
        
        // Check if any resources are low
        boolean inkLow = hardwareService.isInkLow();
        boolean paperLow = hardwareService.isPaperLow();
        boolean cashLow = hardwareService.isCashLow();
        
        // If nothing is low, don't show alarm
        if (!inkLow && !paperLow && !cashLow) {
            return true;
        }
        
        // Show alarm for resources that are low
        ReceiptService.printLowSuppliesAlarm();
        
        // Ask if customer wants to continue
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   CONTINUE WITH TRANSACTION?       ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ 1. Yes - Continue anyway           ║");
        System.out.println("║ 2. No - Cancel transaction         ║");
        System.out.println("╚════════════════════════════════════╝");
        System.out.print("Choice > ");
        
        String choice = scanner.nextLine().trim();
        
        if (choice.equals("1")) {
            System.out.println("✓ Transaction proceeding...");
            return true;
        } else {
            System.out.println("✗ Transaction cancelled");
            return false;
        }
    }
}
