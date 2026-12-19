package com.smarthome.state;

import com.smarthome.device.Device;

public class StatefulDevice implements Device {
    private final Device inner;
    private ConnectionState state = new ConnectedState();

    public StatefulDevice(Device inner) { this.inner = inner; }

    public Device getInner()              { return inner; }
    void setState(ConnectionState state)  { this.state = state; }
    public String getConnectionState()    { return state.name(); }

    public void connect()     { state.connect(this); }
    public void disconnect()  { state.disconnect(this); }
    public void reportFault() { state.reportFault(this); }
    public void repair()      { state.repair(this); }

    @Override public String getId()   { return inner.getId(); }
    @Override public String getName() { return inner.getName(); }
    @Override public void turnOn()    { state.turnOn(this); }
    @Override public void turnOff()   { state.turnOff(this); }
    @Override public boolean isOn()   { return inner.isOn(); }
    @Override public String getStatus() { return inner.getStatus() + " [" + state.name() + "]"; }
}