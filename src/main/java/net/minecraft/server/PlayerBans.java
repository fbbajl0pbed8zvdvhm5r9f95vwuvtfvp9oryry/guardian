package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class PlayerBans extends StoredUserList<GameProfile, PlayerBanEntry> {
    public PlayerBans(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> deserialize(JsonObject jsonObject) {
        return new PlayerBanEntry(jsonObject);
    }

    public boolean isBanned(GameProfile gameProfile) {
        return this.contains(gameProfile);
    }

    @Override
    public String[] getNames() {
        String[] strings = new String[this.getEntries().size()];
        int i = 0;

        for (PlayerBanEntry playerBanEntry : this.getEntries().values()) {
            strings[i++] = playerBanEntry.getUser().getName();
        }

        return strings;
    }

    protected String getKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }

    public GameProfile getProfile(String string) {
        for (PlayerBanEntry playerBanEntry : this.getEntries().values()) {
            if (string.equalsIgnoreCase(playerBanEntry.getUser().getName())) {
                return playerBanEntry.getUser();
            }
        }

        return null;
    }
}

