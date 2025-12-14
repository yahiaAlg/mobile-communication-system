// ============================================================================
// File: src/com/mobile/Main.java
// ============================================================================
package com.mobile;

import com.mobile.model.Antenna;
import com.mobile.model.Phone;
import com.mobile.model.SimCard;
import com.mobile.network.Network;

/**
 * Main class to test the mobile communication system
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Mobile Communication System Test ===\n");

        // Create network and antennas
        Network network = new Network();
        Antenna antenna1 = new Antenna(0, 0, 50, 3);
        Antenna antenna2 = new Antenna(80, 0, 50, 2);
        Antenna antenna3 = new Antenna(40, 70, 50, 2);

        network.addAntenna(antenna1);
        network.addAntenna(antenna2);
        network.addAntenna(antenna3);

        // Try isolated antenna
        Antenna isolatedAntenna = new Antenna(200, 200, 30, 2);
        network.addAntenna(isolatedAntenna);

        System.out.println("Network has " + network.getTotalAntennas() + " antennas\n");

        // Test 1: Successful call
        System.out.println("--- Test 1: Successful Call ---");
        SimCard sim1 = new SimCard("555-0001", 10.0);
        Phone phone1 = new Phone(10, 10, 80);
        phone1.insertSimCard(sim1);
        phone1.setConnectedAntenna(network.findNearestAvailableAntenna(10, 10));
        phone1.makeCall("555-0002", network);
        phone1.endCall();
        System.out.println("Credit remaining: " + sim1.getCreditBalance() + "\n");

        // Test 2: Low battery
        System.out.println("--- Test 2: Low Battery ---");
        Phone phone2 = new Phone(15, 15, 3);
        SimCard sim2 = new SimCard("555-0003", 10.0);
        phone2.insertSimCard(sim2);
        phone2.setConnectedAntenna(network.findNearestAvailableAntenna(15, 15));
        phone2.makeCall("555-0004", network);
        System.out.println();

        // Test 3: Insufficient credit
        System.out.println("--- Test 3: Insufficient Credit ---");
        Phone phone3 = new Phone(20, 20, 80);
        SimCard sim3 = new SimCard("555-0005", 0.2);
        phone3.insertSimCard(sim3);
        phone3.setConnectedAntenna(network.findNearestAvailableAntenna(20, 20));
        phone3.makeCall("555-0006", network);
        System.out.println();

        // Test 4: Out of range
        System.out.println("--- Test 4: Out of Range ---");
        Phone phone4 = new Phone(200, 200, 80);
        SimCard sim4 = new SimCard("555-0007", 10.0);
        phone4.insertSimCard(sim4);
        phone4.makeCall("555-0008", network);
        System.out.println();

        // Test 5: Antenna capacity
        System.out.println("--- Test 5: Antenna at Capacity ---");
        Phone[] phones = new Phone[4];
        for (int i = 0; i < 4; i++) {
            phones[i] = new Phone(5, 5, 80);
            SimCard sim = new SimCard("555-100" + i, 10.0);
            phones[i].insertSimCard(sim);
            phones[i].setConnectedAntenna(network.findNearestAvailableAntenna(5, 5));
            System.out.println("Phone " + (i + 1) + " calling:");
            phones[i].makeCall("555-9999", network);
        }
        System.out.println();

        for (Phone p : phones) {
            if (p.isInCall()) p.endCall();
        }

        // Test 6: Busy phone
        System.out.println("--- Test 6: Receive While Busy ---");
        Phone phone5 = new Phone(10, 10, 80);
        SimCard sim5 = new SimCard("555-2001", 10.0);
        phone5.insertSimCard(sim5);
        phone5.setConnectedAntenna(network.findNearestAvailableAntenna(10, 10));
        phone5.makeCall("555-2002", network);
        phone5.receiveCall();
        phone5.endCall();
        System.out.println();

        // Test 7: Moving call (in range)
        System.out.println("--- Test 7: Moving Call (In Range) ---");
        Phone phone6 = new Phone(10, 10, 80);
        SimCard sim6 = new SimCard("555-3001", 10.0);
        phone6.insertSimCard(sim6);
        phone6.makeCallWithMovement("555-3002", network, 30, 30);
        System.out.println();

        // Test 8: Moving call (out of range)
        System.out.println("--- Test 8: Moving Call (Out of Range) ---");
        Phone phone7 = new Phone(10, 10, 80);
        SimCard sim7 = new SimCard("555-4001", 10.0);
        phone7.insertSimCard(sim7);
        phone7.makeCallWithMovement("555-4002", network, 150, 150);
        System.out.println();

        System.out.println("=== All Tests Complete ===");
    }
}