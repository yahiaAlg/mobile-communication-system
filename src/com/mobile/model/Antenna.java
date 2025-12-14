// ============================================================================
// File: src/com/mobile/model/Antenna.java
// ============================================================================
package com.mobile.model;

/**
 * Represents a cellular antenna providing network coverage
 */
public class Antenna {
    private double positionX;
    private double positionY;
    private double coverageRadius;
    private int maxCapacity;
    private int currentActiveCalls;

    /**
     * Constructor for Antenna
     * @param positionX X coordinate of antenna location
     * @param positionY Y coordinate of antenna location
     * @param coverageRadius Maximum coverage distance
     * @param maxCapacity Maximum simultaneous calls
     */
    public Antenna(double positionX, double positionY, double coverageRadius, int maxCapacity) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.coverageRadius = coverageRadius;
        this.maxCapacity = maxCapacity;
        this.currentActiveCalls = 0;
    }

    /**
     * Checks if a phone position is within antenna coverage
     * @param phoneX Phone X coordinate
     * @param phoneY Phone Y coordinate
     * @return true if phone is in range
     */
    public boolean isInRange(double phoneX, double phoneY) {
        return distanceToPoint(phoneX, phoneY) <= coverageRadius;
    }

    /**
     * Calculates Euclidean distance to a point
     * @param x X coordinate
     * @param y Y coordinate
     * @return Distance to the point
     */
    public double distanceToPoint(double x, double y) {
        return Math.sqrt(Math.pow(x - positionX, 2) + Math.pow(y - positionY, 2));
    }

    /**
     * Increments active call count if capacity allows
     * @return true if call was accepted, false if at capacity
     */
    public boolean incrementActiveCalls() {
        if (canAcceptNewCall()) {
            currentActiveCalls++;
            return true;
        }
        return false;
    }

    /**
     * Decrements active call count
     */
    public void decrementActiveCalls() {
        if (currentActiveCalls > 0) {
            currentActiveCalls--;
        }
    }

    /**
     * Checks if antenna can accept a new call
     * @return true if below capacity limit
     */
    public boolean canAcceptNewCall() {
        return currentActiveCalls < maxCapacity;
    }

    /**
     * Checks if this antenna's coverage overlaps with another antenna
     * @param other Another antenna to check overlap with
     * @return true if coverage areas overlap
     */
    public boolean overlapsWith(Antenna other) {
        double distance = distanceToPoint(other.positionX, other.positionY);
        return distance <= (this.coverageRadius + other.coverageRadius);
    }

    // Getters
    public double getPositionX() {
        return positionX;
    }

    public double getPositionY() {
        return positionY;
    }

    public double getCoverageRadius() {
        return coverageRadius;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getCurrentActiveCalls() {
        return currentActiveCalls;
    }
}