package com.smarthome.service;

import com.smarthome.device.Device;
import com.smarthome.security.Household;
import com.smarthome.security.Role;

public class FacadeDemo {
    public static void main(String[] args) {
        SmartHomeFacade app = new SmartHomeFacade();

        app.register("abdul", "Abdul", "secret123");
        app.register("guest1", "Guest One", "guest123");

        app.login("abdul", "secret123");
        Household home = app.createHousehold("Home");
        app.addMember(home, "guest1", Role.GUEST);
        app.addDevice(home, "Vendor A", "light", "Hall Light");
        app.addDevice(home, "Vendor B", "plug", "Heater Plug");
        app.grantGuestAccess(home, "guest1", "light-1");
        app.logout();

        try {
            app.login("abdul", "wrong-password");
        } catch (IllegalArgumentException e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        app.login("guest1", "guest123");
        for (Device d : app.getDevices(home)) {
            try {
                d.turnOn();
                System.out.println("Turned on: " + d.getStatus());
            } catch (SecurityException e) {
                System.out.println("Blocked: " + e.getMessage());
            }
        }
    }
}