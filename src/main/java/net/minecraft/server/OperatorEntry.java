package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class OperatorEntry extends ServerConfigEntry<GameProfile> {
    private final int permissionLevel;

    public OperatorEntry(GameProfile gameProfile, int i) {
        super(gameProfile);
        this.permissionLevel = i;
    }

    public OperatorEntry(JsonObject jsonObject) {
        super(getProfileFromJson(jsonObject), jsonObject);
        this.permissionLevel = jsonObject.has("level") ? jsonObject.get("level").getAsInt() : 0;
    }

    public int getPermissionLevel() {
        return this.permissionLevel;
    }

    @Override
    protected void serialize(JsonObject jsonObject) {
        if (this.getKey() != null) {
            jsonObject.addProperty("uuid", this.getKey().getId() == null ? "" : this.getKey().getId().toString());
            jsonObject.addProperty("name", this.getKey().getName());
            super.serialize(jsonObject);
            jsonObject.addProperty("level", this.permissionLevel);
        }
    }

    private static GameProfile getProfileFromJson(JsonObject json) {
        if (json.has("uuid") && json.has("name")) {
            String string = json.get("uuid").getAsString();

            UUID uUID;
            try {
                uUID = UUID.fromString(string);
            } catch (Throwable throwable) {
                return null;
            }

            return new GameProfile(uUID, json.get("name").getAsString());
        } else {
            return null;
        }
    }
}

