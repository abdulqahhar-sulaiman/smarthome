package com.smarthome.security;

import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import java.util.*;

public class Household {
    private final String id;
    private final String name;
    private final Map<User, Role> members = new LinkedHashMap<>();
    private final Map<User, Set<String>> guestAccess = new HashMap<>();
    private final List<Device> devices = new ArrayList<>();
    private final DeviceGroup root;

    public Household(String id, String name, User owner) {
        this.id = id;
        this.name = name;
        this.root = new DeviceGroup("root-" + id, name);
        members.put(owner, Role.OWNER);
    }

    public String getId()   { return id; }
    public String getName() { return name; }

    // ---- membership ----

    public void addMember(User actor, User newMember, Role role) {
        requireOwner(actor);
        members.put(newMember, role);
    }

    public void removeMember(User actor, User member) {
        requireOwner(actor);
        if (members.get(member) == Role.OWNER) {
            throw new IllegalArgumentException("The owner cannot be removed");
        }
        members.remove(member);
        guestAccess.remove(member);
    }

    public Optional<Role> getRole(User user) {
        return Optional.ofNullable(members.get(user));
    }

    public List<User> getMembers() {
        return List.copyOf(members.keySet());
    }

    // ---- devices ----

    public void registerDevice(User actor, Device device) {
        Role role = members.get(actor);
        if (role == null || !role.canControlAnyDevice()) {
            throw new SecurityException("Only owners and members can register devices");
        }
        devices.add(device);
        root.add(device);
    }

    public List<Device> getDevices()  {
        return Collections.unmodifiableList(devices);
    }
    public DeviceGroup getRoot() { return root; }

    // ---- guest limits ----

    /** Lets a guest control a device, or every device inside a group or room. */
    public void grantGuestAccess(User actor, User guest, Device target) {
        requireOwner(actor);
        if (members.get(guest) != Role.GUEST) {
            throw new IllegalArgumentException(guest + " is not a guest of this household");
        }
        collectIds(target, guestAccess.computeIfAbsent(guest, g -> new HashSet<>()));
    }

    public void revokeGuestAccess(User actor, User guest, Device target) {
        requireOwner(actor);
        Set<String> toRemove = new HashSet<>();
        collectIds(target, toRemove);
        guestAccess.getOrDefault(guest, new HashSet<>()).removeAll(toRemove);
    }

    /** The single permission check the Proxy will use. */
    public boolean canControl(User user, Device device) {
        Role role = members.get(user);
        if (role == null) return false;
        if (role.canControlAnyDevice()) return true;
        return guestAccess.getOrDefault(user, Set.of()).contains(device.getId());
    }

    // ---- helpers ----

    private void collectIds(Device device, Set<String> ids) {
        ids.add(device.getId());
        if (device instanceof DeviceGroup group) {
            for (Device child : group.getChildren()) {
                collectIds(child, ids);
            }
        }
    }

    private void requireOwner(User actor) {
        if (members.get(actor) != Role.OWNER) {
            throw new SecurityException("Only an owner can do this");
        }
    }
}