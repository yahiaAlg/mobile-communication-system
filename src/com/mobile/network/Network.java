// ============================================================================
// File: src/com/mobile/network/Network.java
// ============================================================================
package com.mobile.network;

import com.mobile.model.Antenna;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a mobile network composed of multiple antennas
 */
public class Network {
    private List<Antenna> antennas;

    /**
     * Constructor for Network
     */
    public Network() {
        this.antennas = new ArrayList<>();
    }

    /**
     * Adds an antenna to the network
     * @param antenna Antenna to add
     * @return true if added successfully
     */
    public boolean addAntenna(Antenna antenna) {
        if (antennas.isEmpty()) {
            antennas.add(antenna);
            return true;
        }

        if (antennaOverlapsWithNetwork(antenna)) {
            antennas.add(antenna);
            return true;
        }

        System.out.println("Cannot add isolated antenna - must overlap with existing coverage");
        return false;
    }

    /**
     * Checks if antenna overlaps with network
     * @param antenna Antenna to check
     * @return true if overlaps with at least one antenna
     */
    public boolean antennaOverlapsWithNetwork(Antenna antenna) {
        for (Antenna existing : antennas) {
            if (antenna.overlapsWith(existing)) {
                return true;
            }
        }
        return false;
    }

    public boolean removeAntenna(Antenna antenna) {
        return antennas.remove(antenna);
    }

    /**
     * Finds the nearest available antenna
     * @param phoneX Phone X coordinate
     * @param phoneY Phone Y coordinate
     * @return Nearest available antenna or null
     */
    public Antenna findNearestAvailableAntenna(double phoneX, double phoneY) {
        Antenna nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Antenna antenna : antennas) {
            if (antenna.isInRange(phoneX, phoneY) && antenna.canAcceptNewCall()) {
                double distance = antenna.distanceToPoint(phoneX, phoneY);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = antenna;
                }
            }
        }

        return nearest;
    }

    /**
     * Checks if position is covered by any antenna
     * @param phoneX Phone X coordinate
     * @param phoneY Phone Y coordinate
     * @return true if position is in coverage
     */
    public boolean isInCoverage(double phoneX, double phoneY) {
        for (Antenna antenna : antennas) {
            if (antenna.isInRange(phoneX, phoneY)) {
                return true;
            }
        }
        return false;
    }

    public List<Antenna> getAntennas() {
        return new ArrayList<>(antennas);
    }

    public int getTotalAntennas() {
        return antennas.size();
    }
}