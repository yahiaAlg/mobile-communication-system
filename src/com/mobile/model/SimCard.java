// ============================================================================
// File: src/com/mobile/model/SimCard.java
// ============================================================================
package com.mobile.model;

/**
 * Represents a SIM card for mobile communication
 */
public class SimCard {
    private String phoneNumber;
    private boolean isActive;
    private double creditBalance;

    /**
     * Constructor for SimCard
     * @param phoneNumber Unique phone number for this SIM
     * @param initialCredit Starting credit balance
     */
    public SimCard(String phoneNumber, double initialCredit) {
        this.phoneNumber = phoneNumber;
        this.creditBalance = initialCredit;
        this.isActive = true;
    }

    /**
     * Deducts credit for a call
     * @param amount Amount to deduct
     * @return true if deduction successful, false if insufficient credit
     */
    public boolean deductCredit(double amount) {
        if (creditBalance >= amount) {
            creditBalance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Checks if SIM has sufficient credit
     * @param amount Required credit amount
     * @return true if credit is sufficient
     */
    public boolean hasSufficientCredit(double amount) {
        return creditBalance >= amount;
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void addCredit(double amount) {
        if (amount > 0) {
            this.creditBalance += amount;
        }
    }

    // Getters and Setters
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isActive() {
        return isActive;
    }

    public double getCreditBalance() {
        return creditBalance;
    }

    public void setCreditBalance(double balance) {
        this.creditBalance = balance;
    }
}