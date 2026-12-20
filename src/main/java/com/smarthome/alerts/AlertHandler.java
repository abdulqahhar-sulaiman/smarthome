
package com.smarthome.alerts;

public abstract class AlertHandler {

    protected AlertHandler nextHandler;

    public void setNextHandler(AlertHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public abstract void handleAlert(Alert alert);

    protected void passToNext(Alert alert) {

        if (nextHandler != null) {
            nextHandler.handleAlert(alert);
        } else {
            System.out.println(
                    "No further handler available for this alert."
            );
        }
    }
}
