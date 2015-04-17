package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class OpEntry extends StoredUserEntry<GameProfile> {
    private final int permissionLevel;
    private final boolean bypassesPlayerLimit;

    public OpEntry(GameProfile gameProfile, int i, boolean bl) {
        super(gameProfile);
        this.permissionLevel = i;
        this.bypassesPlayerLimit = bl;
    }

    public OpEntry(JsonObject jsonObject) {
        super(deserialize(jsonObject), jsonObject);
        this.permissionLevel = jsonObject.has("level") ? jsonObject.get("level").getAsInt() : 0;
        this.bypassesPlayerLimit = jsonObject.has("bypassesPlayerLimit") && jsonObject.get("bypassesPlayerLimit").getAsBoolean();
    }

    public int getPermissionLevel() {
        return this.permissionLevel;
    }

    public boolean bypassesPlayerLimit() {
        return this.bypassesPlayerLimit;
    }

    @Override
    protected void serialize(JsonObject jsonObject) {
        if (this.getUser() != null) {
            jsonObject.addProperty("uuid", this.getUser().getId() == null ? "" : this.getUser().getId().toString());
            jsonObject.addProperty("name", this.getUser().getName());
            super.serialize(jsonObject);
            jsonObject.addProperty("level", this.permissionLevel);
            jsonObject.addProperty("bypassesPlayerLimit", this.bypassesPlayerLimit);
        }
    }

    private static GameProfile deserialize(JsonObject jsonObject) {
        if (jsonObject.has("uuid") && jsonObject.has("name")) {
            String string = jsonObject.get("uuid").getAsString();

            UUID uUID;
            try {
                uUID = UUID.fromString(string);
            } catch (Throwable throwable) {
                return null;
            }

            return new GameProfile(uUID, jsonObject.get("name").getAsString());
        } else {
            return null;
        }
    }
}

