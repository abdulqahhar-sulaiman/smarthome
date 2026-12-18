package com.smarthome.state;

public interface ConnectionState {
    String name();
    void turnOn(StatefulDevice d);
    void turnOff(StatefulDevice d);
    void connect(StatefulDevice d);
    void disconnect(StatefulDevice d);
    void reportFault(StatefulDevice d);
    void repair(StatefulDevice d);
}