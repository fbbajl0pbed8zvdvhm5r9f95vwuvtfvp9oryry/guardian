package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Whitelist extends StoredUserList<GameProfile, WhitelistEntry> {
    public Whitelist(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> deserialize(JsonObject jsonObject) {
        return new WhitelistEntry(jsonObject);
    }

    @Environment(EnvType.SERVER)
    public boolean isWhitelisted(GameProfile gameProfile) {
        return this.contains(gameProfile);
    }

    protected String getKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }

    @Override
    public String[] getNames() {
        String[] strings = new String[this.getEntries().size()];
        int i = 0;

        for (WhitelistEntry whitelistEntry : this.getEntries().values()) {
            strings[i++] = whitelistEntry.getUser().getName();
        }

        return strings;
    }

    public GameProfile getProfile(String string) {
        for (WhitelistEntry whitelistEntry : this.getEntries().values()) {
            if (string.equalsIgnoreCase(whitelistEntry.getUser().getName())) {
                return whitelistEntry.getUser();
            }
        }

        return null;
    }
}

