package net.minecraft.server;

import com.google.gson.JsonObject;

public class ServerConfigEntry {
    private final Object object;

    public ServerConfigEntry(Object var1) {
        this.object = var1;
    }

    protected ServerConfigEntry(Object var1, JsonObject var2) {
        this.object = var1;
    }

    Object getKey() {
        return this.object;
    }

    boolean isInvalid() {
        return false;
    }

    protected void serialize(JsonObject var1) {
    }
}

