package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.Iterator;

public class ServerOpList extends StoredUserList<GameProfile, ServerOpListEntry> {
    public ServerOpList(File file) {
        super(file);
    }

    protected StoredUserEntry<GameProfile> createEntry(JsonObject jsonObject) {
        return new ServerOpListEntry(jsonObject);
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

    public boolean canBypassPlayerLimit(GameProfile gameProfile) {
        ServerOpListEntry serverOpListEntry = (ServerOpListEntry)this.get(gameProfile);
        return serverOpListEntry != null ? serverOpListEntry.getBypassesPlayerLimit() : false;
    }

    protected String getKeyForUser(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }
}

