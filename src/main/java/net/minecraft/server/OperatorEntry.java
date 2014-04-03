package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class OperatorEntry extends ServerConfigEntry {
    private final int permissionLevel;

    public OperatorEntry(GameProfile var1, int var2) {
        super(var1);
        this.permissionLevel = var2;
    }

    public OperatorEntry(JsonObject var1) {
        super(getProfileFromJson(var1), var1);
        this.permissionLevel = var1.has("level") ? var1.get("level").getAsInt() : 0;
    }

    public int getPermissionLevel() {
        return this.permissionLevel;
    }

    @Override
    protected void serialize(JsonObject var1) {
        if (this.getKey() != null) {
            var1.addProperty("uuid", ((GameProfile)this.getKey()).getId() == null ? "" : ((GameProfile)this.getKey()).getId().toString());
            var1.addProperty("name", ((GameProfile)this.getKey()).getName());
            super.serialize(var1);
            var1.addProperty("level", this.permissionLevel);
        }
    }

    private static GameProfile getProfileFromJson(JsonObject var0) {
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

