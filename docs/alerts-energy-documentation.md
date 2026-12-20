# SmartHome Application
## Technical Documentation – Alerts and Energy Management

**Project:** SmartHome Management System  
**Module:** Alerts and Energy Management  
**Branch:** `feature/alerts-energy`

---

## 1. Introduction

The SmartHome application is designed to help users manage household devices and monitor smart-home activities.

This documentation describes two modules:

1. **Alerts Management:** Handles notifications according to their severity and supports alert escalation.
2. **Energy Management:** Applies different energy policies to household devices and estimates energy consumption.

The implementation demonstrates two software design patterns: Chain of Responsibility and Strategy.

## 2. Alerts Management Module

### 2.1 Purpose

The Alerts module provides a structured way to create, process, acknowledge, and escalate notifications.

Alerts can have three severity levels:

- INFO
- WARNING
- CRITICAL

### 2.2 Main Classes

| Class | Responsibility |
|---|---|
| `Alert` | Represents an alert and stores its information. |
| `AlertHandler` | Defines the common interface for alert handlers. |
| `InfoAlertHandler` | Handles INFO-level alerts. |
| `WarningAlertHandler` | Handles WARNING-level alerts. |
| `CriticalAlertHandler` | Handles CRITICAL-level alerts. |
| `AlertChain` | Coordinates the processing of alerts through the handlers. |

### 2.3 Alert Class

The `Alert` class represents an individual notification.

Its information includes:

- Alert ID
- Message
- Severity
- Target user
- Creation date and time
- Acknowledgement status

Important operations:

- `acknowledge()` – Marks an alert as acknowledged.
- `escalate()` – Increases the alert severity from INFO to WARNING and then to CRITICAL.

### 2.4 Chain of Responsibility Design Pattern

The Alerts module uses the Chain of Responsibility pattern.

This pattern allows multiple handlers to process an alert without requiring the alert producer to know the internal details of every handler.

The processing chain is:

`InfoAlertHandler → WarningAlertHandler → CriticalAlertHandler`

The `AlertChain.processAlert()` method coordinates alert processing.

**Benefits:**

- Separates alert processing responsibilities.
- Organises severity handling.
- Supports escalation.
- Makes it easier to introduce additional handlers.

## 3. Energy Management Module

### 3.1 Purpose

The Energy module provides different policies for managing household device settings.

It allows the application to apply energy-management strategies depending on the selected household mode.

### 3.2 Main Classes

| Class | Responsibility |
|---|---|
| `EnergyPolicy` | Defines the common energy-policy interface. |
| `ComfortPolicy` | Applies settings that prioritise comfort. |
| `EcoPolicy` | Applies settings intended to reduce energy consumption. |
| `AwayPolicy` | Turns devices off when the household is away. |
| `EnergyManager` | Selects and applies an energy policy. |
| `EnergyConsumptionSimulator` | Estimates energy consumption using simulated device usage. |
| `EnergyReportTest` | Tests and reports simulated energy results. |

### 3.3 Strategy Design Pattern

The Energy module uses the Strategy design pattern.

The `EnergyPolicy` interface defines the operations that each energy policy must implement.

The available policies are:

**Comfort Policy**
- Prioritises comfortable household conditions.
- Applies comfort-oriented device settings.

**Eco Policy**
- Adjusts device settings to reduce estimated energy consumption.
- Provides an energy-saving alternative.

**Away Policy**
- Turns household devices off.
- Represents a household mode where energy usage is minimised.

The `EnergyManager` provides the following operations:

- `setPolicy()` – Selects the energy policy.
- `applyPolicy()` – Applies the selected policy.
- `getCurrentPolicyName()` – Returns the name of the selected policy.

**Benefits:**

- Policies can be changed without redesigning the manager.
- Each policy has a separate responsibility.
- New energy policies can be added more easily.
- The design improves flexibility and maintainability.

## 4. Energy Consumption Simulation

The `EnergyConsumptionSimulator` estimates daily energy consumption.

The simulation uses example device operating times:

| Device | Simulated usage |
|---|---:|
| Smart Plug | 8 hours |
| Dimmable Light | 5 hours |
| Thermostat | 6 hours |

The thermostat simulation uses these example assumptions:

- At 22°C: 800 W
- At 26°C: 600 W

Energy consumption is calculated using:

**Energy (kWh) = Power (kW) × Time (hours)**

### Example Simulation Results

| Policy | Estimated daily consumption |
|---|---:|
| Comfort | 5.340 kWh |
| Eco | 3.864 kWh |
| Away | 0.000 kWh |

### Estimated Energy Savings

Eco policy compared with Comfort policy:

- Energy saved: 1.476 kWh per day.
- Percentage reduction: 27.64%.

These results are based on simulation assumptions, not actual electricity-meter readings.

## 5. User Interface Integration

The modules are integrated into the main application navigation through `MainShell`.

The relevant user-interface classes include:

- `AlertsPage` – Provides access to alert functionality.
- `EnergyPage` – Provides access to energy-management functionality.
- `MainShell` – Registers and displays application pages.

The user can navigate between the Dashboard, Alerts, and Energy sections through the application sidebar.

## 6. Testing

The modules should be tested to verify that their functionality works correctly.

### Alerts Testing

1. Create an INFO alert.
2. Process the alert using `AlertChain`.
3. Verify that the appropriate handler processes it.
4. Test acknowledgement.
5. Test escalation from INFO to WARNING and then CRITICAL.
6. Verify that notifications and escalation messages are displayed as expected.

### Energy Testing

1. Select the Comfort policy.
2. Apply the policy.
3. Select the Eco policy and apply it.
4. Select the Away policy and apply it.
5. Run the energy consumption simulation.
6. Compare the estimated consumption for each policy.

The expected simulation results are:

- Comfort: 5.340 kWh.
- Eco: 3.864 kWh.
- Away: 0.000 kWh.

## 7. How to Run the Application

1. Open the project in IntelliJ IDEA.
2. Ensure the project is configured with JDK 25.
3. Locate `Launcher.java`.
4. Right-click the file.
5. Select **Run 'Launcher.main()'**.
6. Log in using an existing account.
7. Open the Alerts or Energy section from the sidebar.

## 8. Conclusion

The Alerts and Energy modules demonstrate how software design patterns can improve the organisation and flexibility of a SmartHome application.

The Chain of Responsibility pattern provides structured alert processing and escalation.

The Strategy pattern allows the application to switch between different energy-management policies.

Together, these modules contribute to a more modular, maintainable, and flexible SmartHome system.

## 9. Limitations

- Energy results are simulated estimates rather than real electricity-meter measurements.
- Energy estimates depend on the assumptions used in the simulator.
- Alert handling is implemented within the application; this documentation does not claim external SMS or push-notification delivery.

