package org.example;

import org.hibernate.Session;

/**
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: authentication logic.
 * It ONLY handles user authentication - nothing else.
 * Previously, this logic was mixed in ATMController (violation of SRP).
 * Now it's isolated and focused.
 *
 * SINGLETON PATTERN:
 * Only ONE instance of AuthenticationService exists throughout the application.
 * - Private constructor prevents external instantiation
 * - Static getInstance() provides access to the single instance
 * - Lazy initialization: created only when first accessed
 * - Thread-safe implementation ensures correct behavior in multi-threaded environments
 *
 * IMPLEMENTATION OF IUserService:
 * By implementing IUserService interface, this class conforms to the contract.
 * It can be swapped with other IUserService implementations (e.g., LDAPAuthService, etc.)
 * without changing ATMController.
 *
 * OOP - ENCAPSULATION:
 * Hibernation session management is encapsulated inside this service.
 * Callers don't need to know HOW authentication queries are executed,
 * just that they get a User object or null.
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * - ATMController doesn't instantiate databases or sessions
 * - ATMController depends on IUserService interface
 * - This class handles the low-level database details
 * - High-level modules (ATMController) don't depend on low-level modules (Hibernate)
 *   They depend on abstractions (IUserService)
 *
 * Benefits:
 * - Authentication can be changed/improved without touching ATMController
 * - Easy to test with mock implementations
 * - Single reason to change = easier maintenance
 * - Clear responsibility: authentication only
 * - Only one instance in memory = efficient resource usage
 */
public class AuthenticationService implements IUserService {
    
    // SINGLETON INSTANCE - Static reference to the single instance
    private static AuthenticationService instance;
    
    // PRIVATE CONSTRUCTOR - Prevents instantiation from outside
    private AuthenticationService() {}
    
    /**
     * SINGLETON GETTER - Thread-safe lazy initialization
     * Returns the same instance every time getInstance() is called.
     * Synchronized block ensures only one thread can create the instance.
     */
    public static AuthenticationService getInstance() {
        if (instance == null) {
            synchronized (AuthenticationService.class) {
                if (instance == null) {
                    instance = new AuthenticationService();
                }
            }
        }
        return instance;
    }
    
    /**
     * OOP - POLYMORPHISM:
     * This method implements the contract from IUserService.
     * It's the concrete implementation of abstract behavior.
     * Other implementations could use LDAP, OAuth, etc.
     */
    @Override
    public User authenticate(String id, String pin, String role) {
        // Database session is opened and closed within this method
        // (resource management is isolated here)
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM User WHERE (cardNumber=:id OR username=:id) AND pin=:p AND role=:r",
                    User.class)
                    .setParameter("id", id)
                    .setParameter("p", pin)
                    .setParameter("r", role)
                    .setMaxResults(1)
                    .uniqueResult();
        }
        // Resource is automatically closed due to try-with-resources
    }
}

