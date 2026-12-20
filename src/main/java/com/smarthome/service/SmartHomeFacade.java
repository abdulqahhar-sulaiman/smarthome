package com.smarthome.service;

import com.smarthome.device.Device;
import com.smarthome.factory.DeviceFactory;
import com.smarthome.factory.VendorAFactory;
import com.smarthome.factory.VendorBFactory;
import com.smarthome.security.*;
import java.util.*;
import com.smarthome.group.DeviceGroup;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.simulated.TemperatureSensor;
import com.smarthome.simulated.Thermostat;
import com.smarthome.state.StatefulDevice;

/** Simple entry point the GUI talks to. Hides accounts, households, factories and proxies. */
public class SmartHomeFacade {
    private final AccountService accounts = new AccountService();
    private final Map<String, Household> households = new LinkedHashMap<>();
    private final Map<String, DeviceFactory> vendors = new LinkedHashMap<>();
    private User currentUser;
    private int householdCounter = 0;
    private int deviceCounter = 0;
    private int nodeCounter = 0;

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

    /** What setPower reports back: how many devices changed and how many the Proxy blocked. */
    public record PowerResult(int changed, int blocked) {}

    // ---- structure (hierarchy of rooms, groups and devices) ----

    /** The household's root group, for drawing the tree and reading status. Use the methods below to change things. */
    public DeviceGroup getHierarchy(Household household) {
        requireLogin();
        if (household.getRole(currentUser).isEmpty()) {
            throw new SecurityException("You are not a member of this household");
        }
        return household.getRoot();
    }

    public DeviceGroup addGroup(Household household, DeviceGroup parent, String name) {
        requireManager(household);
        DeviceGroup group = new DeviceGroup("group-" + (++nodeCounter), name);
        parent.add(group);
        return group;
    }

    public Device addDevice(Household household, DeviceGroup parent, DeviceType type, String name) {
        requireManager(household);
        Device device = createDevice(type, "dev-" + (++nodeCounter), name);
        parent.add(device);
        return device;
    }

    public void removeFromGroup(Household household, DeviceGroup parent, Device child) {
        requireManager(household);
        parent.remove(child);
    }

    /** Turns a device, room or whole home on/off. Each device is checked by the Proxy individually. */
    public PowerResult setPower(Household household, Device target, boolean on) {
        requireLogin();
        if (household.getRole(currentUser).isEmpty()) {
            throw new SecurityException("You are not a member of this household");
        }
        List<Device> leaves = new ArrayList<>();
        collectLeaves(target, leaves);

        int changed = 0;
        int blocked = 0;
        for (Device leaf : leaves) {
            Device guarded = new ProtectedDevice(leaf, household, currentUser);
            try {
                if (on) guarded.turnOn(); else guarded.turnOff();
                changed++;
            } catch (SecurityException e) {
                blocked++;
            }
        }
        return new PowerResult(changed, blocked);
    }

    private Device createDevice(DeviceType type, String id, String name) {
        DeviceFactory vendorA = vendors.get("Vendor A");
        DeviceFactory vendorB = vendors.get("Vendor B");
        return switch (type) {
            case DIMMABLE_LIGHT -> new DimmableLight(id, name);
            case SMART_PLUG -> new SmartPlug(id, name);
            case THERMOSTAT -> new Thermostat(id, name);
            case TEMPERATURE_SENSOR -> new TemperatureSensor(id, name);
            case VENDOR_A_LIGHT -> new StatefulDevice(vendorA.createLight(id, name));
            case VENDOR_B_LIGHT -> new StatefulDevice(vendorB.createLight(id, name));
            case VENDOR_A_PLUG -> new StatefulDevice(vendorA.createPlug(id, name));
            case VENDOR_B_PLUG -> new StatefulDevice(vendorB.createPlug(id, name));
        };
    }

    private void requireManager(Household household) {
        requireLogin();
        Role role = household.getRole(currentUser)
                .orElseThrow(() -> new SecurityException("You are not a member of this household"));
        if (!role.canControlAnyDevice()) {
            throw new SecurityException("Guests cannot change the home's structure");
        }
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