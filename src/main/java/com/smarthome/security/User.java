package com.smarthome.security;

import java.util.Objects;

public class User {
    private final String id;
    private final String username;
    private final String displayName;

    public User(String id, String username, String displayName) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
    }

    public String getId()          { return id; }
    public String getUsername()    { return username; }
    public String getDisplayName() { return displayName; }

    @Override public boolean equals(Object o) {
        return o instanceof User other && id.equals(other.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() { return displayName + " (" + username + ")"; }
}