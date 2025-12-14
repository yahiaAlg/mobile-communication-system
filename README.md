```mermaid
classDiagram
    class Phone {
        -double batteryLevel
        -double positionX
        -double positionY
        -boolean isInCall
        -SimCard simCard
        -Antenna connectedAntenna
        +Phone(positionX: double, positionY: double, batteryLevel: double)
        +canMakeCall(): boolean
        +canReceiveCall(): boolean
        +makeCall(recipientNumber: String, network: Network): boolean
        +makeCallWithMovement(recipientNumber: String, network: Network, newX: double, newY: double): boolean
        +receiveCall(): boolean
        +endCall(): void
        +moveToPosition(newX: double, newY: double): void
        +charge(amount: double): void
        +insertSimCard(simCard: SimCard): void
        +removeSimCard(): SimCard
        +getBatteryLevel(): double
        +getPositionX(): double
        +getPositionY(): double
        +isCharged(): boolean
        +getSimCard(): SimCard
        +getConnectedAntenna(): Antenna
        +setConnectedAntenna(antenna: Antenna): void
    }

    class SimCard {
        -String phoneNumber
        -boolean isActive
        -double creditBalance
        +SimCard(phoneNumber: String, initialCredit: double)
        +deductCredit(amount: double): boolean
        +hasSufficientCredit(amount: double): boolean
        +activate(): void
        +deactivate(): void
        +addCredit(amount: double): void
        +getPhoneNumber(): String
        +isActive(): boolean
        +getCreditBalance(): double
        +setCreditBalance(balance: double): void
    }

    class Antenna {
        -double positionX
        -double positionY
        -double coverageRadius
        -int maxCapacity
        -int currentActiveCalls
        +Antenna(positionX: double, positionY: double, radius: double, maxCapacity: int)
        +isInRange(phoneX: double, phoneY: double): boolean
        +incrementActiveCalls(): boolean
        +decrementActiveCalls(): void
        +canAcceptNewCall(): boolean
        +distanceToPoint(x: double, y: double): double
        +overlapsWith(other: Antenna): boolean
        +getPositionX(): double
        +getPositionY(): double
        +getCoverageRadius(): double
        +getMaxCapacity(): int
        +getCurrentActiveCalls(): int
    }

    class Network {
        -List~Antenna~ antennas
        +Network()
        +addAntenna(antenna: Antenna): boolean
        +removeAntenna(antenna: Antenna): boolean
        +findNearestAvailableAntenna(phoneX: double, phoneY: double): Antenna
        +isInCoverage(phoneX: double, phoneY: double): boolean
        +antennaOverlapsWithNetwork(antenna: Antenna): boolean
        +getAntennas(): List~Antenna~
        +getTotalCoverage(): int
    }

    Phone "1" --> "0..1" SimCard : has
    Phone "0..*" --> "0..1" Antenna : connected to
    Network "1" o-- "1..*" Antenna : contains
    Antenna "1" --> "0..*" Phone : serves
```

I'll create a comprehensive class diagram for this mobile communication system and explain the design decisions.## Design Logic and Explanation

### **Class Attributes Design**

**1. Phone Class**
- **batteryLevel** (double): Tracks battery percentage (0-100) to determine if phone is charged
- **positionX, positionY** (double): Cartesian coordinates for calculating distance to antennas
- **isInCall** (boolean): Prevents receiving new calls during active communication
- **simCard** (SimCard): Reference to associated SIM card (can be null if no SIM inserted)
- **connectedAntenna** (Antenna): Tracks which antenna currently serves the phone

**2. SimCard Class**
- **phoneNumber** (String): Unique identifier for the SIM card
- **isActive** (boolean): Determines if SIM can be used for communication
- **creditBalance** (double): Tracks available calling credit

**3. Antenna Class**
- **positionX, positionY** (double): Geographic location for range calculations
- **coverageRadius** (double): Maximum distance for signal coverage
- **maxCapacity** (int): Maximum simultaneous calls supported
- **currentActiveCalls** (int): Real-time tracking of active communications

**4. Network Class**
- **antennas** (List): Collection of all antennas forming the network infrastructure

### **Relationship Multiplicities**

**Phone → SimCard (1 to 0..1)**
- A phone can exist without a SIM card
- A phone can have at most one SIM card at a time
- A SIM card belongs to exactly one phone when inserted

**Phone → Antenna (0..* to 0..1)**
- Multiple phones can connect to one antenna
- A phone connects to zero (out of range) or one antenna at a time
- Bidirectional navigation allows antenna to track connected phones

**Network → Antenna (1 to 1..*)**
- Composition relationship (antennas are part of network structure)
- A network must have at least one antenna to function
- Antennas can only be added if they overlap with existing coverage

### **Key Method Design Decisions**

**Phone Methods:**
- **makeCall()** vs **makeCallWithMovement()**: Separate methods for stationary and mobile scenarios
- **canMakeCall()** and **canReceiveCall()**: Validation methods checking all prerequisites (battery, SIM, credit, coverage, capacity)
- **moveToPosition()**: Updates coordinates and checks if still in antenna range

**Antenna Methods:**
- **isInRange()**: Uses Euclidean distance formula: √((x₂-x₁)² + (y₂-y₁)²)
- **incrementActiveCalls()**: Returns boolean to indicate success/failure based on capacity
- **overlapsWith()**: Validates that antenna coverage intersects with another antenna (for network constraint)

**Network Methods:**
- **findNearestAvailableAntenna()**: Combines distance calculation with capacity checking
- **antennaOverlapsWithNetwork()**: Ensures no isolated antennas violate the connectivity requirement

### **Design Principles Applied**

1. **Encapsulation**: All attributes are private with public getters/setters
2. **Single Responsibility**: Each class has one clear purpose
3. **Dependency Management**: Phone depends on SimCard and Antenna, but they remain independent
4. **Validation Logic**: Distributed appropriately (credit in SimCard, capacity in Antenna)
5. **State Management**: Boolean flags (isInCall, isActive) prevent invalid operations

This design ensures the system enforces all business rules while maintaining flexibility for extension (e.g., adding call duration, roaming features, or different antenna types).