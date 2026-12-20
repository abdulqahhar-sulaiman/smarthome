

package com.smarthome.alerts;

public class AlertChain {

    private final AlertHandler firstHandler;

    public AlertChain() {

        InfoAlertHandler info = new InfoAlertHandler();

        WarningAlertHandler warning = new WarningAlertHandler();

        CriticalAlertHandler critical = new CriticalAlertHandler();

        info.setNextHandler(warning);

        warning.setNextHandler(critical);

        firstHandler = info;
    }

    public void processAlert(Alert alert) {

        firstHandler.handleAlert(alert);
    }
}

