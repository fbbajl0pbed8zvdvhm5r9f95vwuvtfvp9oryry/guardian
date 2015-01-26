package net.minecraft.server;

import com.google.gson.JsonObject;

public class StoredUserEntry<T> {
    private final T user;

    public StoredUserEntry(T object) {
        this.user = object;
    }

    protected StoredUserEntry(T object, JsonObject jsonObject) {
        this.user = object;
    }

    T getUser() {
        return this.user;
    }

    boolean hasExpired() {
        return false;
    }

    protected void serialize(JsonObject jsonObject) {
    }
}

