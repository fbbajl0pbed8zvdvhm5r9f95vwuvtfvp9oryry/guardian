package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.Iterator;

public class UserBanList extends StoredUserList<GameProfile, UserBanListEntry> {
    public UserBanList(File file) {
        super(file);
    }

    protected StoredUserEntry<GameProfile> createEntry(JsonObject jsonObject) {
        return new UserBanListEntry(jsonObject);
    }

    public boolean isBanned(GameProfile gameProfile) {
        return this.contains(gameProfile);
    }

    public String[] getUserList() {
        String[] strings = new String[this.getEntries().size()];
        int i = 0;

        StoredUserEntry storedUserEntry;
        for(Iterator var3 = this.getEntries().iterator(); var3.hasNext(); strings[i++] = ((GameProfile)storedUserEntry.getUser()).getName()) {
            storedUserEntry = (StoredUserEntry)var3.next();
        }

        return strings;
    }

    protected String getKeyForUser(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }
}

