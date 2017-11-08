package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class PlayerBanEntry extends BanEntry<GameProfile> {
    public PlayerBanEntry(GameProfile gameProfile) {
        this(gameProfile, null, null, null, null);
    }

    public PlayerBanEntry(GameProfile gameProfile, @Nullable Date date, @Nullable String string, @Nullable Date date2, @Nullable String string2) {
        super(gameProfile, date2, string, date2, string2);
    }

    public PlayerBanEntry(JsonObject jsonObject) {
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

    @Override
    public Text getDisplayName() {
        GameProfile gameProfile = this.getUser();
        return new LiteralText(gameProfile.getName() != null ? gameProfile.getName() : Objects.toString(gameProfile.getId(), "(Unknown)"));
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

