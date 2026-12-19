package com.smarthome.state;

public class ConnectedState implements ConnectionState {
    @Override public String name() { return "Connected"; }
    @Override public void turnOn(StatefulDevice d)  { d.getInner().turnOn(); }
    @Override public void turnOff(StatefulDevice d) { d.getInner().turnOff(); }
    @Override public void connect(StatefulDevice d) { }
    @Override public void disconnect(StatefulDevice d)  { d.setState(new DisconnectedState()); }
    @Override public void reportFault(StatefulDevice d) { d.setState(new FaultyState()); }
    @Override public void repair(StatefulDevice d) { }
}