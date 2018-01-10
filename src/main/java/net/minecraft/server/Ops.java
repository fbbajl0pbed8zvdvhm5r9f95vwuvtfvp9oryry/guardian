package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class Ops extends StoredUserList<GameProfile, OpEntry> {
    public Ops(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<GameProfile> deserialize(JsonObject jsonObject) {
        return new OpEntry(jsonObject);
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

    public int getOpPermissionLevel(GameProfile gameProfile) {
        OpEntry opEntry = this.get(gameProfile);
        return opEntry != null ? opEntry.getPermissionLevel() : 0;
    }

    public boolean bypassesPlayerLimit(GameProfile gameProfile) {
        OpEntry opEntry = this.get(gameProfile);
        return opEntry != null ? opEntry.bypassesPlayerLimit() : false;
    }

    protected String getKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }
}

