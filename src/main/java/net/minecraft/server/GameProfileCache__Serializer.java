package net.minecraft.server;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

class GameProfileCache__Serializer implements JsonDeserializer, JsonSerializer {
    private GameProfileCache__Serializer(GameProfileCache var1) {
        this.f_32797515 = var1;
    }

    public JsonElement serialize(GameProfileCache__Entry var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("name", var1.getProfile().getName());
        UUID var5 = var1.getProfile().getId();
        var4.addProperty("uuid", var5 == null ? "" : var5.toString());
        var4.addProperty("expiresOn", GameProfileCache.DATE_FORMAT.format(var1.getExpirationDate()));
        return var4;
    }

    public GameProfileCache__Entry deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            JsonObject var4 = var1.getAsJsonObject();
            JsonElement var5 = var4.get("name");
            JsonElement var6 = var4.get("uuid");
            JsonElement var7 = var4.get("expiresOn");
            if (var5 != null && var6 != null) {
                String var8 = var6.getAsString();
                String var9 = var5.getAsString();
                Date var10 = null;
                if (var7 != null) {
                    try {
                        var10 = GameProfileCache.DATE_FORMAT.parse(var7.getAsString());
                    } catch (ParseException var14) {
                        var10 = null;
                    }
                }

                if (var9 != null && var8 != null) {
                    UUID var11;
                    try {
                        var11 = UUID.fromString(var8);
                    } catch (Throwable var13) {
                        return null;
                    }

                    return new GameProfileCache__Entry(this.f_32797515, new GameProfile(var11, var9), var10, null);
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}

