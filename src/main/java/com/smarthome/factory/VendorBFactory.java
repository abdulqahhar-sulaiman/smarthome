package com.smarthome.factory;

import com.smarthome.adapter.VendorBLightAdapter;
import com.smarthome.adapter.VendorBPlugAdapter;
import com.smarthome.device.Device;
import com.smarthome.vendor.VendorBLight;
import com.smarthome.vendor.VendorBPlug;

public class VendorBFactory implements DeviceFactory {
    @Override public String getVendorName() { return "Vendor B"; }

    @Override public Device createLight(String id, String name) {
        return new VendorBLightAdapter(id, name, new VendorBLight());
    }

    @Override public Device createPlug(String id, String name) {
        return new VendorBPlugAdapter(id, name, new VendorBPlug());
    }
}