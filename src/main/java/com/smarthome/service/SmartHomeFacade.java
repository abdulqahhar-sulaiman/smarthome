package com.smarthome.service;

import com.smarthome.device.Device;
import com.smarthome.factory.DeviceFactory;
import com.smarthome.factory.VendorAFactory;
import com.smarthome.factory.VendorBFactory;
import com.smarthome.security.*;
import java.util.*;
import com.smarthome.group.DeviceGroup;

/** Simple entry point the GUI talks to. Hides accounts, households, factories and proxies. */
public class SmartHomeFacade {
    private final AccountService accounts = new AccountService();
    private final Map<String, Household> households = new LinkedHashMap<>();
    private final Map<String, DeviceFactory> vendors = new LinkedHashMap<>();
    private User currentUser;
    private int householdCounter = 0;
    private int deviceCounter = 0;

    public SmartHomeFacade() {
        for (DeviceFactory f : List.of(new VendorAFactory(), new VendorBFactory())) {
            vendors.put(f.getVendorName(), f);
        }
    }

    // ---- accounts ----

    public User register(String username, String displayName, String password) {
        return accounts.register(username, displayName, password);
    }

    public User login(String username, String password) {
        currentUser = accounts.login(username, password);
        return currentUser;
    }

    public void logout()           { currentUser = null; }
    public User getCurrentUser()   { return currentUser; }

    // ---- households ----

    public Household createHousehold(String name) {
        requireLogin();
        Household h = new Household("h" + (++householdCounter), name, currentUser);
        households.put(h.getId(), h);
        return h;
    }

    public List<Household> getMyHouseholds() {
        requireLogin();
        return households.values().stream()
                .filter(h -> h.getRole(currentUser).isPresent())
                .toList();
    }
    /** The user's first household, created automatically on first use. */
    public Household getDefaultHousehold() {
        requireLogin();
        List<Household> mine = getMyHouseholds();
        return mine.isEmpty()
                ? createHousehold(currentUser.getDisplayName() + "'s Home")
                : mine.get(0);
    }

    public void addMember(Household household, String username, Role role) {
        requireLogin();
        User user = accounts.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No such user: " + username));
        household.addMember(currentUser, user, role);
    }

    // ---- devices ----

    public List<String> getVendorNames() {
        return List.copyOf(vendors.keySet());
    }

    /** Creates a device through the vendor's factory and returns the protected view of it. */
    public Device addDevice(Household household, String vendorName, String type, String name) {
        requireLogin();
        DeviceFactory factory = vendors.get(vendorName);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown vendor: " + vendorName);
        }
        String id = type.toLowerCase() + "-" + (++deviceCounter);
        Device device = switch (type.toLowerCase()) {
            case "light" -> factory.createLight(id, name);
            case "plug" -> factory.createPlug(id, name);
            default -> throw new IllegalArgumentException("Unknown device type: " + type);
        };
        household.registerDevice(currentUser, device);
        return new ProtectedDevice(device, household, currentUser);
    }

    /** Every device is returned wrapped in a proxy for the logged-in user. */
    public List<Device> getDevices(Household household) {
        requireLogin();
        if (household.getRole(currentUser).isEmpty()) {
            throw new SecurityException("You are not a member of this household");
        }
        List<Device> view = new ArrayList<>();
        for (Device d : household.getDevices()) {
            view.add(new ProtectedDevice(d, household, currentUser));
        }
        return view;
    }

    /** Every individual device in the household tree, each wrapped in a Proxy for the current user. */
    public List<Device> getProtectedLeafDevices(Household household) {
        requireLogin();
        if (household.getRole(currentUser).isEmpty()) {
            throw new SecurityException("You are not a member of this household");
        }
        List<Device> leaves = new ArrayList<>();
        collectLeaves(household.getRoot(), leaves);
        List<Device> view = new ArrayList<>();
        for (Device d : leaves) {
            view.add(new ProtectedDevice(d, household, currentUser));
        }
        return view;
    }

    /** Turns off the whole household tree. The Proxy decides whether this user is allowed to. */
    public void turnAllOff(Household household) {
        requireLogin();
        new ProtectedDevice(household.getRoot(), household, currentUser).turnOff();
    }

    private void collectLeaves(Device device, List<Device> out) {
        if (device instanceof DeviceGroup group) {
            for (Device child : group.getChildren()) {
                collectLeaves(child, out);
            }
        } else {
            out.add(device);
        }
    }

    public void grantGuestAccess(Household household, String guestUsername, String deviceId) {
        requireLogin();
        User guest = accounts.findByUsername(guestUsername)
                .orElseThrow(() -> new IllegalArgumentException("No such user: " + guestUsername));
        Device device = household.getDevices().stream()
                .filter(d -> d.getId().equals(deviceId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No such device: " + deviceId));
        household.grantGuestAccess(currentUser, guest, device);
    }

    public void grantGuestAccess(Household household, String guestUsername, Device target) {
        requireLogin();
        User guest = accounts.findByUsername(guestUsername)
                .orElseThrow(() -> new IllegalArgumentException("No such user: " + guestUsername));
        household.grantGuestAccess(currentUser, guest, target);
    }

    public void revokeGuestAccess(Household household, String guestUsername, Device target) {
        requireLogin();
        User guest = accounts.findByUsername(guestUsername)
                .orElseThrow(() -> new IllegalArgumentException("No such user: " + guestUsername));
        household.revokeGuestAccess(currentUser, guest, target);
    }

    private void requireLogin() {
        if (currentUser == null) {
            throw new IllegalStateException("Please log in first");
        }
    }
}