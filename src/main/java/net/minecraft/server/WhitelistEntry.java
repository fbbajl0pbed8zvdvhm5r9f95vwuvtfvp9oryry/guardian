package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class WhitelistEntry extends StoredUserEntry<GameProfile> {
    public WhitelistEntry(GameProfile gameProfile) {
        super(gameProfile);
    }

    public WhitelistEntry(JsonObject jsonObject) {
        super(deserialize(jsonObject), jsonObject);
    }

    @Override
    protected void serialize(JsonObject jsonObject) {
        if (this.getUser() != null) {
            jsonObject.addProperty("uuid", this.getUser().getId() == null ? "" : this.getUser().getId().toString());
            jsonObject.addProperty("name", this.getUser().getName());
            super.serialize(jsonObject);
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

