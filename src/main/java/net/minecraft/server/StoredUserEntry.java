package net.minecraft.server;

import com.google.gson.JsonObject;

public class StoredUserEntry {
    private final Object user;

    public StoredUserEntry(Object var1) {
        this.user = var1;
    }

    protected StoredUserEntry(Object var1, JsonObject var2) {
        this.user = var1;
    }

    Object getUser() {
        return this.user;
    }

    boolean hasExpired() {
        return false;
    }

    protected void serialize(JsonObject var1) {
    }
}

