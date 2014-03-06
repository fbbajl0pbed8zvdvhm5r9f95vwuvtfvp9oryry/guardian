package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.Date;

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
            var1.addProperty("uuid", ((GameProfile)this.getUser()).getId());
            var1.addProperty("name", ((GameProfile)this.getUser()).getName());
            super.serialize(var1);
        }
    }

    private static GameProfile deserialize(JsonObject var0) {
        return var0.has("uuid") && var0.has("name") ? new GameProfile(var0.get("uuid").getAsString(), var0.get("name").getAsString()) : null;
    }
}

