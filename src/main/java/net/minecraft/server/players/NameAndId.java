package net.minecraft.server.players;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;

public record NameAndId(UUID id, String name) {
    public NameAndId(GameProfile gameProfile) {
        this(gameProfile.getId(), gameProfile.getName());
    }

    @Nullable
    public static NameAndId fromJson(JsonObject jsonObject) {
        if (jsonObject.has("uuid") && jsonObject.has("name")) {
            String string = jsonObject.get("uuid").getAsString();

            UUID uUID;
            try {
                uUID = UUID.fromString(string);
            } catch (Throwable throwable) {
                return null;
            }

            return new NameAndId(uUID, jsonObject.get("name").getAsString());
        } else {
            return null;
        }
    }

    public void appendTo(JsonObject jsonObject) {
        jsonObject.addProperty("uuid", this.id().toString());
        jsonObject.addProperty("name", this.name());
    }

    public static NameAndId createOffline(String string) {
        UUID uUID = UUIDUtil.createOfflinePlayerUUID(string);
        return new NameAndId(uUID, string);
    }
}

