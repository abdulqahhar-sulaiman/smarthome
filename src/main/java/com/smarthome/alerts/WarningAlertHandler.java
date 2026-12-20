
package com.smarthome.alerts;

public class WarningAlertHandler extends AlertHandler {

    @Override
    public void handleAlert(Alert alert) {

        if (alert.getSeverity() == AlertSeverity.WARNING) {

            System.out.println("WARNING ALERT: "
                    + alert.getMessage());

            System.out.println("Notifying household owner: "
                    + alert.getTargetUser());

            if (alert.isAcknowledged()) {

                System.out.println(
                        "WARNING alert acknowledged. No further escalation needed."
                );

                return;
            }

            System.out.println(
                    "WARNING alert not acknowledged. Escalating to CRITICAL..."
            );

            alert.escalate();

            passToNext(alert);

        } else {

            passToNext(alert);
        }
    }
}
