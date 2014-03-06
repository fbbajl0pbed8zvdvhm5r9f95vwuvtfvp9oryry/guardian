package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;

public class OpEntry extends StoredUserEntry {
    private final int permissionLevel;

    public OpEntry(GameProfile var1, int var2) {
        super(var1);
        this.permissionLevel = var2;
    }

    public OpEntry(JsonObject var1) {
        super(deserialize(var1), var1);
        this.permissionLevel = var1.has("level") ? var1.get("level").getAsInt() : 0;
    }

    public int getPermissionLevel() {
        return this.permissionLevel;
    }

    @Override
    protected void serialize(JsonObject var1) {
        if (this.getUser() != null) {
            var1.addProperty("uuid", ((GameProfile)this.getUser()).getId());
            var1.addProperty("name", ((GameProfile)this.getUser()).getName());
            super.serialize(var1);
            var1.addProperty("level", this.permissionLevel);
        }
    }

    private static GameProfile deserialize(JsonObject var0) {
        return var0.has("uuid") && var0.has("name") ? new GameProfile(var0.get("uuid").getAsString(), var0.get("name").getAsString()) : null;
    }
}

