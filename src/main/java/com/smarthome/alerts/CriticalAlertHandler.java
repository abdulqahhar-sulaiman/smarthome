
package com.smarthome.alerts;

public class CriticalAlertHandler extends AlertHandler {

    @Override
    public void handleAlert(Alert alert) {

        if (alert.getSeverity() == AlertSeverity.CRITICAL) {

            System.out.println("CRITICAL ALERT: "
                    + alert.getMessage());

            System.out.println(
                    "URGENT: Notifying household owner: "
                            + alert.getTargetUser()
            );

            if (alert.isAcknowledged()) {

                System.out.println(
                        "CRITICAL alert acknowledged."
                );

            } else {

                System.out.println(
                        "CRITICAL alert remains unresolved. Maximum escalation reached!"
                );
            }

        } else {

            System.out.println(
                    "Alert could not be processed by the critical handler."
            );
        }
    }
}
