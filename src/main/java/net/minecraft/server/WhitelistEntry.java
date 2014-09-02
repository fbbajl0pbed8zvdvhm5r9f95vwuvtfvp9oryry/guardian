package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class WhitelistEntry extends ServerConfigEntry {
    public WhitelistEntry(GameProfile var1) {
        super(var1);
    }

    public WhitelistEntry(JsonObject var1) {
        super(deserializeProfile(var1), var1);
    }

    @Override
    protected void serialize(JsonObject var1) {
        if (this.getKey() != null) {
            var1.addProperty("uuid", ((GameProfile)this.getKey()).getId() == null ? "" : ((GameProfile)this.getKey()).getId().toString());
            var1.addProperty("name", ((GameProfile)this.getKey()).getName());
            super.serialize(var1);
        }
    }

    private static GameProfile deserializeProfile(JsonObject var0) {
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

