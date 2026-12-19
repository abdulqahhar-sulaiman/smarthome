package com.smarthome.factory;

import com.smarthome.adapter.VendorALightAdapter;
import com.smarthome.adapter.VendorAPlugAdapter;
import com.smarthome.device.Device;
import com.smarthome.vendor.VendorALight;
import com.smarthome.vendor.VendorAPlug;

public class VendorAFactory implements DeviceFactory {
    @Override public String getVendorName() { return "Vendor A"; }

    @Override public Device createLight(String id, String name) {
        return new VendorALightAdapter(id, name, new VendorALight());
    }

    @Override public Device createPlug(String id, String name) {
        return new VendorAPlugAdapter(id, name, new VendorAPlug(id));
    }
}