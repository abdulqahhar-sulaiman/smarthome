package com.smarthome.state;

public class DisconnectedState implements ConnectionState {
    @Override public String name() { return "Disconnected"; }
    @Override public void turnOn(StatefulDevice d)  { System.out.println("  Blocked: " + d.getName() + " is disconnected."); }
    @Override public void turnOff(StatefulDevice d) { System.out.println("  Blocked: " + d.getName() + " is disconnected."); }
    @Override public void connect(StatefulDevice d) { d.setState(new ConnectedState()); }
    @Override public void disconnect(StatefulDevice d) { }
    @Override public void reportFault(StatefulDevice d) { d.setState(new FaultyState()); }
    @Override public void repair(StatefulDevice d) { }
}