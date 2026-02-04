package org.example;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * OOP - ENCAPSULATION:
 * This entity encapsulates transaction data.
 * - Private fields (id, account, type, amount, timestamp) are hidden
 * - Public getters and setters provide controlled access
 * - Prevents external code from directly manipulating transaction records
 *
 * OOP - ASSOCIATION (Aggregation):
 * This class has a Many-to-One relationship with Account.
 * - Many TransactionRecords belong to ONE Account
 * - This represents a real-world relationship
 * - Hibernate manages this relationship through database foreign key
 *
 * SINGLE RESPONSIBILITY PRINCIPLE (SRP):
 * This class has ONE reason to change: transaction record schema changes
 * - It doesn't handle transaction processing logic
 * - It doesn't handle balance updates
 * - It ONLY represents a transaction record/audit log
 * - Transaction logic is in CustomerServiceImpl
 *
 * OOP - DATA HIDING (Encapsulation):
 * By using private fields with public getters/setters:
 * - We can ensure timestamp is set correctly
 * - We can prevent modification of historical records (make setters protected)
 * - We can add validation for amounts, types, etc.
 * - We provide a stable interface while allowing internal changes
 *
 * OOP - ABSTRACTION:
 * This class abstracts the concept of a "TransactionAuditLog" in the ATM system.
 * Other classes don't need to know HOW transaction logs are stored.
 * They just use TransactionRecord objects through this interface.
 *
 * INHERITANCE:
 * This class implicitly inherits from Object.
 * Could extend AbstractAuditRecord if we had common audit patterns.
 *
 * Benefits of this structure:
 * - Immutable audit trail: transaction records shouldn't be modified
 * - Easy to query transaction history through Hibernate
 * - Clear separation: transaction records vs. transaction processing logic
 */
@Entity
@Table(name = "transactions")
public class TransactionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // OOP - ASSOCIATION:
    // Many-to-One relationship: many transactions belong to one account
    // In the database: transactions.account_id foreign key -> accounts.id
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    // Transaction type: "DEPOSIT", "WITHDRAW", "TRANSFER IN", "TRANSFER OUT"
    private String type;

    private double amount;
    private LocalDateTime timestamp;

    // ====== GETTERS AND SETTERS - Encapsulation ======
    // All fields have getters for reading transaction history
    // Setters allow initial creation of transaction records
    // In a real system, we might make these immutable (no setters after creation)

    public int getId() { 
        return id; 
    }

    public Account getAccount() { 
        return account; 
    }
    
    public void setAccount(Account account) { 
        this.account = account; 
    }

    public String getType() { 
        return type; 
    }
    
    public void setType(String type) { 
        this.type = type; 
    }

    public double getAmount() { 
        return amount; 
    }
    
    public void setAmount(double amount) { 
        this.amount = amount; 
    }

    public LocalDateTime getTimestamp() { 
        return timestamp; 
    }
    
    public void setTimestamp(LocalDateTime timestamp) { 
        this.timestamp = timestamp; 
    }
}
