
package com.smarthome.alerts;

public class InfoAlertHandler extends AlertHandler {

    @Override
    public void handleAlert(Alert alert) {

        if (alert.getSeverity() == AlertSeverity.INFO) {

            System.out.println("INFO ALERT: "
                    + alert.getMessage());

            System.out.println("Notifying household member: "
                    + alert.getTargetUser());

            if (alert.isAcknowledged()) {

                System.out.println(
                        "INFO alert acknowledged. No escalation needed."
                );

                return;
            }

            System.out.println(
                    "INFO alert not acknowledged. Escalating to WARNING..."
            );

            alert.escalate();

            passToNext(alert);

        } else {

            passToNext(alert);
        }
    }
}
