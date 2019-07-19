package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class UserWhiteListEntry extends StoredUserEntry<GameProfile> {
    public UserWhiteListEntry(GameProfile gameProfile) {
        super(gameProfile);
    }

    public UserWhiteListEntry(JsonObject jsonObject) {
        super(createGameProfile(jsonObject), jsonObject);
    }

    protected void serialize(JsonObject jsonObject) {
        if (this.getUser() != null) {
            jsonObject.addProperty("uuid", ((GameProfile)this.getUser()).getId() == null ? "" : ((GameProfile)this.getUser()).getId().toString());
            jsonObject.addProperty("name", ((GameProfile)this.getUser()).getName());
            super.serialize(jsonObject);
        }
    }

    private static GameProfile createGameProfile(JsonObject jsonObject) {
        if (jsonObject.has("uuid") && jsonObject.has("name")) {
            String string = jsonObject.get("uuid").getAsString();

            UUID uUID2;
            try {
                uUID2 = UUID.fromString(string);
            } catch (Throwable var4) {
                return null;
            }

            return new GameProfile(uUID2, jsonObject.get("name").getAsString());
        } else {
            return null;
        }
    }
}

