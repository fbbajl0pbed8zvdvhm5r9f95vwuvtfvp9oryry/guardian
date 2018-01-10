package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class Whitelist extends StoredUserList<GameProfile, WhitelistEntry> {
    public Whitelist(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> deserialize(JsonObject jsonObject) {
        return new WhitelistEntry(jsonObject);
    }

    public boolean isWhitelisted(GameProfile gameProfile) {
        return this.contains(gameProfile);
    }

    @Override
    public String[] getNames() {
        String[] strings = new String[this.getUsers().size()];
        int i = 0;

        for (StoredUserEntry<GameProfile> storedUserEntry : this.getUsers()) {
            strings[i++] = storedUserEntry.getUser().getName();
        }

        return strings;
    }

    protected String getKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }
}

