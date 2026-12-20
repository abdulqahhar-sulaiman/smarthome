
package com.smarthome.alerts;

import java.time.LocalDateTime;

public class Alert {

    private final String id;
    private final String message;
    private AlertSeverity severity;
    private final LocalDateTime createdAt;
    private final String targetUser;

    private boolean acknowledged;

    public Alert(String id, String message,
                 AlertSeverity severity, String targetUser) {

        this.id = id;
        this.message = message;
        this.severity = severity;
        this.targetUser = targetUser;
        this.createdAt = LocalDateTime.now();
        this.acknowledged = false;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getTargetUser() {
        return targetUser;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void acknowledge() {
        acknowledged = true;
    }

    public boolean escalate() {

        if (severity == AlertSeverity.INFO) {
            severity = AlertSeverity.WARNING;
            return true;
        }

        if (severity == AlertSeverity.WARNING) {
            severity = AlertSeverity.CRITICAL;
            return true;
        }

        return false;
    }
}
