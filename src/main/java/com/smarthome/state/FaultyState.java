package com.smarthome.state;

public class FaultyState implements ConnectionState {
    @Override public String name() { return "Faulty"; }
    @Override public void turnOn(StatefulDevice d)  { System.out.println("  Blocked: " + d.getName() + " has a fault."); }
    @Override public void turnOff(StatefulDevice d) { System.out.println("  Blocked: " + d.getName() + " has a fault."); }
    @Override public void connect(StatefulDevice d)    { System.out.println("  Repair " + d.getName() + " first."); }
    @Override public void disconnect(StatefulDevice d) { System.out.println("  Repair " + d.getName() + " first."); }
    @Override public void reportFault(StatefulDevice d) { }
    @Override public void repair(StatefulDevice d) { d.setState(new ConnectedState()); }
}