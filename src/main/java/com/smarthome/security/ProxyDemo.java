package com.smarthome.security;

import com.smarthome.device.Device;
import com.smarthome.factory.DeviceFactory;
import com.smarthome.factory.VendorAFactory;
import com.smarthome.group.DeviceGroup;

public class ProxyDemo {
    public static void main(String[] args) {
        User owner = new User("u1", "abdul", "Abdul");
        User guest = new User("u2", "guest1", "Guest One");

        Household home = new Household("h1", "Home", owner);
        home.addMember(owner, guest, Role.GUEST);

        DeviceFactory vendor = new VendorAFactory();
        Device heater = vendor.createPlug("plug-1", "Heater Plug");
        Device lamp = vendor.createLight("light-2", "Guest Room Lamp");
        DeviceGroup guestRoom = new DeviceGroup("room-2", "Guest Room");
        guestRoom.add(lamp);

        home.registerDevice(owner, heater);
        home.registerDevice(owner, guestRoom);
        home.grantGuestAccess(owner, guest, guestRoom);

        Device ownerHeater = new ProtectedDevice(heater, home, owner);
        ownerHeater.turnOn();
        System.out.println("Owner turns heater on: " + ownerHeater.getStatus());

        Device guestHeater = new ProtectedDevice(heater, home, guest);
        try {
            guestHeater.turnOff();
        } catch (SecurityException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        Device guestRoomView = new ProtectedDevice(guestRoom, home, guest);
        guestRoomView.turnOn();
        System.out.println("Guest turns guest room on: " + guestRoomView.getStatus());
    }
}