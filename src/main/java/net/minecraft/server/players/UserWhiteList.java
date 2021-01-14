package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserWhiteList extends StoredUserList<GameProfile, UserWhiteListEntry> {
    public UserWhiteList(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> createEntry(JsonObject entryData) {
        return new UserWhiteListEntry(entryData);
    }

    /**
     * Returns true if the profile is in the whitelist.
     */
    public boolean isWhiteListed(GameProfile profile) {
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

