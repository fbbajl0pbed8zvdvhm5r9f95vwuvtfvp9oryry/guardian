package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Whitelist extends StoredUserList {
    public Whitelist(File var1) {
        super(var1);
    }

    @Override
    protected StoredUserEntry deserialize(JsonObject var1) {
        return new WhitelistEntry(var1);
    }

    @Environment(EnvType.SERVER)
    public boolean isWhitelisted(GameProfile var1) {
        return this.contains(var1);
    }

    protected String getKey(GameProfile var1) {
        return var1.getId().toString();
    }

    @Override
    public String[] getNames() {
        String[] var1 = new String[this.getEntries().size()];
        int var2 = 0;

        for (WhitelistEntry var4 : this.getEntries().values()) {
            var1[var2++] = ((GameProfile)var4.getUser()).getName();
        }

        return var1;
    }

    public GameProfile getProfile(String var1) {
        for (WhitelistEntry var3 : this.getEntries().values()) {
            if (var1.equalsIgnoreCase(((GameProfile)var3.getUser()).getName())) {
                return (GameProfile)var3.getUser();
            }
        }

        return null;
    }
}

