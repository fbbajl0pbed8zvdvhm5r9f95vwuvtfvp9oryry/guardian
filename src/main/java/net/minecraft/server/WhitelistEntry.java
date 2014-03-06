package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;

public class WhitelistEntry extends StoredUserEntry {
    public WhitelistEntry(GameProfile var1) {
        super(var1);
    }

    public WhitelistEntry(JsonObject var1) {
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

