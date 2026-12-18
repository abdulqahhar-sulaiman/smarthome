package com.smarthome.group;

import com.smarthome.device.Device;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public class DeviceGroup implements Device {
    private final String id;
    private final String name;
    private final List<Device> children = new ArrayList<>();

    public DeviceGroup(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void add(Device device)    { children.add(device); }
    public void remove(Device device) { children.remove(device); }
    public List<Device> getChildren() { return Collections.unmodifiableList(children); }
    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }

    @Override public void turnOn() {
        for (Device d : children) d.turnOn();
    }

    @Override public void turnOff() {
        for (Device d : children) d.turnOff();
    }

    @Override public boolean isOn() {
        return !children.isEmpty() && children.stream().allMatch(Device::isOn);
    }

    @Override public String getStatus() {
        StringBuilder sb = new StringBuilder(name + ": " + (isOn() ? "ON" : "NOT ALL ON") + " [");
        for (int i = 0; i < children.size(); i++) {
            if (i > 0) sb.append("; ");
            sb.append(children.get(i).getStatus());
        }
        return sb.append("]").toString();
    }
}