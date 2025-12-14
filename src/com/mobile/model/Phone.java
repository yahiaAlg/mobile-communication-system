// ============================================================================
// File: src/com/mobile/model/Phone.java
// ============================================================================
package com.mobile.model;

import com.mobile.network.Network;

/**
 * Represents a mobile phone device
 */
public class Phone {
    private static final double MIN_BATTERY_LEVEL = 5.0;
    private static final double CALL_COST_PER_MINUTE = 0.5;

    private double batteryLevel;
    private double positionX;
    private double positionY;
    private boolean isInCall;
    private SimCard simCard;
    private Antenna connectedAntenna;

    /**
     * Constructor for Phone
     * @param positionX Initial X coordinate
     * @param positionY Initial Y coordinate
     * @param batteryLevel Initial battery level (0-100)
     */
    public Phone(double positionX, double positionY, double batteryLevel) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.batteryLevel = Math.min(100, Math.max(0, batteryLevel));
        this.isInCall = false;
        this.simCard = null;
        this.connectedAntenna = null;
    }

    /**
     * Checks if phone can make a call
     * @return true if all conditions are met
     */
    public boolean canMakeCall() {
        return isCharged() && 
               simCard != null && 
               simCard.isActive() && 
               simCard.hasSufficientCredit(CALL_COST_PER_MINUTE) &&
               !isInCall &&
               connectedAntenna != null;
    }

    /**
     * Checks if phone can receive a call
     * @return true if phone is available
     */
    public boolean canReceiveCall() {
        return isCharged() && 
               !isInCall &&
               connectedAntenna != null;
    }

    /**
     * Makes a stationary call
     * @param recipientNumber Phone number to call
     * @param network Network to use for call
     * @return true if call was successfully initiated
     */
    public boolean makeCall(String recipientNumber, Network network) {
        if (connectedAntenna == null) {
            connectedAntenna = network.findNearestAvailableAntenna(positionX, positionY);
        }

        if (!canMakeCall()) {
            System.out.println("Cannot make call - requirements not met");
            return false;
        }

        if (connectedAntenna.incrementActiveCalls()) {
            isInCall = true;
            simCard.deductCredit(CALL_COST_PER_MINUTE);
            System.out.println("Call initiated to " + recipientNumber);
            return true;
        }

        System.out.println("Antenna at capacity - call failed");
        return false;
    }

    /**
     * Makes a call while moving to a new position
     * @param recipientNumber Phone number to call
     * @param network Network to use
     * @param newX New X coordinate
     * @param newY New Y coordinate
     * @return true if call completes successfully
     */
    public boolean makeCallWithMovement(String recipientNumber, Network network, double newX, double newY) {
        if (!makeCall(recipientNumber, network)) {
            return false;
        }

        System.out.println("Moving during call from (" + positionX + "," + positionY + 
                         ") to (" + newX + "," + newY + ")");

        moveToPosition(newX, newY);

        if (!network.isInCoverage(positionX, positionY)) {
            System.out.println("Call dropped - moved out of coverage");
            endCall();
            return false;
        }

        Antenna newAntenna = network.findNearestAvailableAntenna(positionX, positionY);
        if (newAntenna != null && newAntenna != connectedAntenna) {
            connectedAntenna.decrementActiveCalls();
            connectedAntenna = newAntenna;
            connectedAntenna.incrementActiveCalls();
            System.out.println("Handoff to new antenna");
        }

        System.out.println("Call completed successfully");
        endCall();
        return true;
    }

    /**
     * Receives an incoming call
     * @return true if call was received
     */
    public boolean receiveCall() {
        if (!canReceiveCall()) {
            System.out.println("Cannot receive call");
            return false;
        }

        if (connectedAntenna.incrementActiveCalls()) {
            isInCall = true;
            System.out.println("Call received");
            return true;
        }

        return false;
    }

    /**
     * Ends the current call
     */
    public void endCall() {
        if (isInCall && connectedAntenna != null) {
            connectedAntenna.decrementActiveCalls();
            isInCall = false;
            System.out.println("Call ended");
        }
    }

    /**
     * Moves phone to new position
     * @param newX New X coordinate
     * @param newY New Y coordinate
     */
    public void moveToPosition(double newX, double newY) {
        this.positionX = newX;
        this.positionY = newY;

        if (connectedAntenna != null && !connectedAntenna.isInRange(positionX, positionY)) {
            if (isInCall) {
                System.out.println("Moved out of range during call - disconnecting");
                endCall();
            }
            connectedAntenna = null;
        }
    }

    public void charge(double amount) {
        this.batteryLevel = Math.min(100, this.batteryLevel + amount);
    }

    public void insertSimCard(SimCard simCard) {
        this.simCard = simCard;
    }

    public SimCard removeSimCard() {
        SimCard removed = this.simCard;
        this.simCard = null;
        return removed;
    }

    public boolean isCharged() {
        return batteryLevel >= MIN_BATTERY_LEVEL;
    }

    // Getters and Setters
    public double getBatteryLevel() {
        return batteryLevel;
    }

    public double getPositionX() {
        return positionX;
    }

    public double getPositionY() {
        return positionY;
    }

    public SimCard getSimCard() {
        return simCard;
    }

    public Antenna getConnectedAntenna() {
        return connectedAntenna;
    }

    public void setConnectedAntenna(Antenna antenna) {
        this.connectedAntenna = antenna;
    }

    public boolean isInCall() {
        return isInCall;
    }
}