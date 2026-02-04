package org.example;

/**
 * APPLICATION ENTRY POINT
 * 
 * SINGLETON PATTERN:
 * Starts the singleton ATMController instance.
 * 
 * Simple and clean - just run the ATM.
 */
public class App {
    public static void main(String[] args) {
        // Run the Singleton controller
        org.example.ATMController.getInstance().start();
    }
}
