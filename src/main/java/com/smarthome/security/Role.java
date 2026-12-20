package com.smarthome.security;

public enum Role {
    OWNER, MEMBER, GUEST;

    public boolean canManageHousehold()  { return this == OWNER; }
    public boolean canControlAnyDevice() { return this != GUEST; }
}