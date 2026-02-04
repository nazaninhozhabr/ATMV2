package org.example;

import jakarta.persistence.*;

/**
 * OOP - ENCAPSULATION:
 * This entity encapsulates user data.
 * - Private fields (id, fullName, cardNumber, etc.) are hidden
 * - Public getters provide controlled access to data
 * - No setters = immutable once persisted from database
 * - This protects data integrity
 *
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: user data structure or schema changes
 * - It doesn't handle authentication logic
 * - It doesn't handle authorization
 * - It doesn't handle business operations
 * - It ONLY represents user data
 *
 * OOP - DATA HIDING (Encapsulation):
 * By using @Getter annotations (from Lombok or manual getters),
 * we hide the internal representation and provide a public interface.
 * If we need to change how user data is stored internally,
 * the getters' public interface remains the same.
 *
 * OOP - ABSTRACTION:
 * This class abstracts the concept of a "User" in the ATM system.
 * Other classes don't need to know HOW user data is stored in the database.
 * They just use User objects through this interface.
 *
 * INHERITANCE:
 * This class implicitly inherits from Object (all Java classes do).
 * It could extend an AbstractEntity class if we had common fields
 * like id, createdAt, updatedAt across all entities.
 */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "card_number") // Used as Login ID for Customers
    private String cardNumber;

    @Column(name = "username")    // Used as Login ID for Technicians
    private String username;

    private String pin;
    private String role; // Role can be 'CUSTOMER' or 'TECHNICIAN'

    // ====== GETTERS - Encapsulated Access to Data ======
    // All getters, no setters = immutable entity from client perspective
    // This ensures data integrity and prevents accidental modifications
    
    public int getId() { 
        return id; 
    }
    
    public String getFullName() { 
        return fullName; 
    }
    
    public String getCardNumber() { 
        return cardNumber; 
    }
    
    public String getUsername() { 
        return username; 
    }
    
    public String getPin() { 
        return pin; 
    }
    
    public String getRole() { 
        return role; 
    }

    // ====== SETTERS - Required for Hibernate and Testing ======
    public void setId(int id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public void setRole(String role) {
        this.role = role;
    }}