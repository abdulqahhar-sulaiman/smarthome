package com.smarthome.device;

import java.util.Map;

public interface Configurable {
    void setSetting(String key, int value);
    int getSetting(String key);
    Map<String, Integer> getAllSettings();
}