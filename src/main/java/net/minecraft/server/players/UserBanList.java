package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserBanList extends StoredUserList<GameProfile, UserBanListEntry> {
    public UserBanList(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> createEntry(JsonObject entryData) {
        return new UserBanListEntry(entryData);
    }

    public boolean isBanned(GameProfile profile) {
        return this.contains(profile);
    }

    @Override
    public String[] getUserList() {
        String[] strings = new String[this.getEntries().size()];
        int i = 0;

        for (StoredUserEntry<GameProfile> storedUserEntry : this.getEntries()) {
            strings[i++] = storedUserEntry.getUser().getName();
        }

        return strings;
    }

    /**
     * Gets the key value for the given object
     */
    protected String getKeyForUser(GameProfile obj) {
        return obj.getId().toString();
    }
}

