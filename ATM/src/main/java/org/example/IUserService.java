package org.example;

/**
 * INTERFACE SEGREGATION PRINCIPLE (ISP):
 * This interface segregates authentication concerns into a single, focused contract.
 * By creating this interface, we define ONLY what's needed for authentication.
 * Clients don't need to know about all other service methods - just authentication.
 *
 * OOP - ABSTRACTION:
 * This interface abstracts the authentication logic, hiding implementation details.
 * The actual implementation (AuthenticationService) can change without affecting
 * classes that depend on this interface.
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController depends on this interface (abstraction), not on AuthenticationService (concrete class).
 * This allows for easy testing with mock implementations and loose coupling.
 *
 * Benefits:
 * - Easy to swap implementations for testing (mock, stub, etc.)
 * - Changes to authentication logic don't affect the controller
 * - Single responsibility: this interface is only about authentication
 */
public interface IUserService {
    /**
     * Authenticate a user based on ID and PIN.
     * @param id User ID (card number or username)
     * @param pin User PIN
     * @param role User role (CUSTOMER or TECHNICIAN)
     * @return User object if authenticated, null otherwise
     */
    User authenticate(String id, String pin, String role);
}
