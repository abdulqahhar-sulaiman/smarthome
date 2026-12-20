package com.smarthome.automation;

import com.smarthome.command.Command;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledRule {

    private final Command command;
    private final ExecutionHistory history;
    private final ScheduledExecutorService scheduler;

    public ScheduledRule(Command command, ExecutionHistory history) {
        this.command = command;
        this.history = history;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void start(long intervalSeconds) {
        if (intervalSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Interval must be greater than zero."
            );
        }

        scheduler.scheduleAtFixedRate(() -> {
            command.execute();

            if (history != null) {
                history.recordEvent("Scheduled command executed");
            }

        }, 0, intervalSeconds, TimeUnit.SECONDS);
    }

    public void stop() {
        scheduler.shutdownNow();

        if (history != null) {
            history.recordEvent("Scheduled rule stopped");
        }
    }
}