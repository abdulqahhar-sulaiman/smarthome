package com.smarthome.automation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ExecutionHistory {

    private final List<String> events = new ArrayList<>();

    public void recordEvent(String event) {
        String entry = LocalDateTime.now() + " - " + event;
        events.add(entry);
        System.out.println(entry);
    }

    public void showHistory() {
        System.out.println("\n--- EXECUTION HISTORY ---");

        for (String event : events) {
            System.out.println(event);
        }
    }

    public List<String> getEvents() {
        return new ArrayList<>(events);
    }
}