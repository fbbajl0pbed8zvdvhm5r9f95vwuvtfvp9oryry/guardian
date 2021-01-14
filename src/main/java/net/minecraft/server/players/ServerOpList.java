package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class ServerOpList extends StoredUserList<GameProfile, ServerOpListEntry> {
    public ServerOpList(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> createEntry(JsonObject entryData) {
        return new ServerOpListEntry(entryData);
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

    public boolean canBypassPlayerLimit(GameProfile profile) {
        ServerOpListEntry serverOpListEntry = this.get(profile);
        return serverOpListEntry != null ? serverOpListEntry.getBypassesPlayerLimit() : false;
    }

    /**
     * Gets the key value for the given object
     */
    protected String getKeyForUser(GameProfile obj) {
        return obj.getId().toString();
    }
}

