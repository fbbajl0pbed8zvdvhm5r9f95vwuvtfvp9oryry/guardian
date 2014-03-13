package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.Date;
import java.util.UUID;

public class PlayerBanEntry extends BanEntry {
    public PlayerBanEntry(GameProfile var1) {
        this(var1, null, null, null, null);
    }

    public PlayerBanEntry(GameProfile var1, Date var2, String var3, Date var4, String var5) {
        super(var1, var4, var3, var4, var5);
    }

    public PlayerBanEntry(JsonObject var1) {
        super(deserialize(var1), var1);
    }

    @Override
    protected void serialize(JsonObject var1) {
        if (this.getUser() != null) {
            var1.addProperty("uuid", ((GameProfile)this.getUser()).getId() == null ? "" : ((GameProfile)this.getUser()).getId().toString());
            var1.addProperty("name", ((GameProfile)this.getUser()).getName());
            super.serialize(var1);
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

