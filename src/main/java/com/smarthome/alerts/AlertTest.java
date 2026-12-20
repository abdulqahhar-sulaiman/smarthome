
package com.smarthome.alerts;

public class AlertTest {

    public static void main(String[] args) {

        AlertChain chain = new AlertChain();

        System.out.println("===== SMART HOME ALERT SYSTEM =====");

        // TEST 1: Unacknowledged alert
        System.out.println("\n===== TEST 1: ESCALATION =====");

        Alert alert1 = new Alert(
                "A001",
                "Electricity consumption is unusually high.",
                AlertSeverity.INFO,
                "Maluong"
        );

        chain.processAlert(alert1);

        System.out.println("\nFinal severity: "
                + alert1.getSeverity());


        // TEST 2: Acknowledged alert
        System.out.println("\n===== TEST 2: ACKNOWLEDGED ALERT =====");

        Alert alert2 = new Alert(
                "A002",
                "Living room light switched on.",
                AlertSeverity.INFO,
                "Maluong"
        );

        alert2.acknowledge();

        chain.processAlert(alert2);

        System.out.println("\nFinal severity: "
                + alert2.getSeverity());
    }
}
