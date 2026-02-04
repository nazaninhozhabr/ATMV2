package org.example;

/**
 * INTERFACE SEGREGATION PRINCIPLE (ISP):
 * This interface segregates customer-specific banking operations.
 * Clients that need customer operations use only THIS interface, not a bloated
 * "IService" interface that includes technician operations too.
 * Each role gets its own focused interface.
 *
 * OOP - POLYMORPHISM:
 * Different implementations of ICustomerService can provide different behaviors
 * while maintaining the same contract. This enables runtime polymorphism.
 *
 * OOP - ABSTRACTION:
 * The interface abstracts banking operations (checkBalance, deposit, etc.)
 * from their implementation details. Clients don't care HOW transactions happen,
 * just WHAT operations are available.
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController depends on this interface, not on CustomerServiceImpl.
 * This loose coupling makes the system flexible and testable.
 *
 * Benefits:
 * - Customer-specific operations don't leak into technician services
 * - Easy to implement different strategies (e.g., BalanceCheckWithCache, etc.)
 * - Clear separation of concerns between customer and technician roles
 */
public interface ICustomerService {
    void checkBalance(int userId);
    void deposit(int userId, double amount);
    void withdraw(int userId, double amount);
    void transfer(int fromUserId, String targetCard, double amount);
}
