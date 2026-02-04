package org.example;

import jakarta.persistence.*;

/**
 * OOP - ENCAPSULATION:
 * This entity encapsulates account data and behavior.
 * - Private fields (id, user, balance) are hidden
 * - Public getters and setters provide controlled access
 * - Changes to internal representation don't affect other classes
 *
 * OOP - ASSOCIATION (Composition/Aggregation):
 * This class has a relationship with the User entity via @OneToOne.
 * - An Account BELONGS TO a User
 * - This establishes a real-world relationship in code
 * - Hibernate manages this relationship through the database foreign key
 *
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: account data structure or schema changes
 * - It doesn't handle transactions
 * - It doesn't handle business logic
 * - It ONLY represents account data and structure
 * - Transaction logic is in CustomerServiceImpl
 *
 * OOP - DATA HIDING (Encapsulation):
 * By using private fields with public getters/setters:
 * - We can add validation in setters if needed (e.g., prevent negative balance)
 * - We can log changes to account data
 * - We can maintain class invariants
 * - We provide a stable interface even if internals change
 *
 * OOP - ABSTRACTION:
 * This class abstracts the concept of a "BankAccount" in the ATM system.
 * Other classes don't need to know HOW account data is persisted.
 * They just use Account objects through this interface.
 *
 * INHERITANCE:
 * This class implicitly inherits from Object.
 * Could extend AbstractEntity if we had common patterns across entities.
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // OOP - ASSOCIATION:
    // Establishing a One-to-One relationship with the User entity.
    // This allows us to access user details directly from the account object.
    // In the database: accounts.user_id foreign key -> users.id
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "balance")
    private double balance;

    // Default constructor required by Hibernate ORM (persistence provider needs this)
    public Account() {}

    // ====== GETTERS AND SETTERS - Encapsulation ======
    // Providing public access to private fields.
    // This is CONTROLLED access - we can add validation, logging, etc.
    // If we need to add rules like "balance can't be negative", we do it here.

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        // We could add validation here:
        // if (balance < 0) throw new IllegalArgumentException("Balance cannot be negative");
        this.balance = balance;
    }

    /**
     * OOP - ENCAPSULATION & DELEGATION:
     * This method delegates to the associated User entity.
     * It returns the user's card number which uniquely identifies the account holder.
     * This is the "account number" from customer perspective.
     * 
     * @return The card number of the customer who owns this account
     */
    public String getAccountNumber() {
        if (user != null) {
            return user.getCardNumber();
        }
        return "N/A";
    }
}
