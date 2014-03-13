package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class PlayerBans extends StoredUserList {
    public PlayerBans(File var1) {
        super(var1);
    }

    @Override
    protected StoredUserEntry deserialize(JsonObject var1) {
        return new PlayerBanEntry(var1);
    }

    public boolean isBanned(GameProfile var1) {
        return this.contains(var1);
    }

    @Override
    public String[] getNames() {
        String[] var1 = new String[this.getEntries().size()];
        int var2 = 0;

        for (PlayerBanEntry var4 : this.getEntries().values()) {
            var1[var2++] = ((GameProfile)var4.getUser()).getName();
        }

        return var1;
    }

    protected String getKey(GameProfile var1) {
        return var1.getId().toString();
    }

    public GameProfile getProfile(String var1) {
        for (PlayerBanEntry var3 : this.getEntries().values()) {
            if (var1.equalsIgnoreCase(((GameProfile)var3.getUser()).getName())) {
                return (GameProfile)var3.getUser();
            }
        }

        return null;
    }
}

