package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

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
            var1.addProperty("uuid", ((GameProfile)this.getUser()).getId() == null ? "" : ((GameProfile)this.getUser()).getId().toString());
            var1.addProperty("name", ((GameProfile)this.getUser()).getName());
            super.serialize(var1);
            var1.addProperty("level", this.permissionLevel);
        }
    }

    private static GameProfile deserialize(JsonObject var0) {
        if (var0.has("uuid") && var0.has("name")) {
            String var1 = var0.get("uuid").getAsString();

            UUID var2;
            try {
                var2 = UUID.fromString(var1);
            } catch (Throwable var4) {
                return null;
            }

            return new GameProfile(var2, var0.get("name").getAsString());
        } else {
            return null;
        }
    }
}

