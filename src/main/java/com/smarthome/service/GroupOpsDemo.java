package com.smarthome.service;

import com.smarthome.group.DeviceGroup;
import com.smarthome.security.Household;
import com.smarthome.security.Role;

public class GroupOpsDemo {
    public static void main(String[] args) {
        SmartHomeFacade app = new SmartHomeFacade();
        app.register("owner", "Owner", "secret123");
        app.register("guest1", "Guest One", "guest123");

        app.login("owner", "secret123");
        Household home = app.getDefaultHousehold();
        DeviceGroup root = app.getHierarchy(home);

        DeviceGroup guestRoom = app.addGroup(home, root, "Guest Room");
        DeviceGroup kitchen = app.addGroup(home, root, "Kitchen");
        app.addDevice(home, guestRoom, DeviceType.DIMMABLE_LIGHT, "Guest Lamp");
        app.addDevice(home, kitchen, DeviceType.SMART_PLUG, "Kettle Plug");

        app.addMember(home, "guest1", Role.GUEST);
        app.grantGuestAccess(home, "guest1", guestRoom);

        var ownerResult = app.setPower(home, root, true);
        System.out.println("Owner turns the whole home on: " + ownerResult);
        app.logout();

        app.login("guest1", "guest123");
        var guestResult = app.setPower(home, root, false);
        System.out.println("Guest turns the whole home off: " + guestResult);
        System.out.println(home.getRoot().getStatus());
    }
}