package org.example;

/**
 * INTERFACE SEGREGATION PRINCIPLE (ISP):
 * This interface segregates technician-specific operations.
 * Technicians don't see customer banking operations; customers don't see diagnostics.
 * Each role has a focused interface with ONLY relevant methods.
 *
 * OPEN/CLOSED PRINCIPLE (OCP):
 * The system is OPEN for extension: new technician operations can be added to this interface.
 * The system is CLOSED for modification: existing code doesn't change when new operations are added.
 * Example: Future versions can add viewBackupLogs(), runSecurityAudit(), etc.
 *
 * OOP - POLYMORPHISM:
 * Different technician service implementations can provide different diagnostics
 * or logging strategies while conforming to this contract.
 *
 * DEPENDENCY INVERSION PRINCIPLE (DIP):
 * ATMController depends on this interface, not on TechnicianServiceImpl.
 *
 * Benefits:
 * - Role-based access control through interfaces
 * - System can be extended with new technician features without modifying existing code
 * - Clear contract for what technicians can do in the system
 */
public interface ITechnicianService {
    void runDiagnostics();
    void viewTransactionLogs();
}
