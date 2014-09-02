package net.minecraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelElementTexture;
import net.minecraft.util.JsonHelper;

@Environment(EnvType.CLIENT)
class class_2444 implements JsonDeserializer {
    public ModelElementTexture deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        float[] var5 = this.method_10006(var4);
        int var6 = this.method_10005(var4);
        return new ModelElementTexture(var5, var6);
    }

    protected int method_10005(JsonObject var1) {
        int var2 = JsonHelper.getInt(var1, "rotation", 0);
        if (var2 >= 0 && var2 % 90 == 0 && var2 / 90 <= 3) {
            return var2;
        } else {
            throw new JsonParseException("Invalid rotation " + var2 + " found, only 0/90/180/270 allowed");
        }
    }

    private float[] method_10006(JsonObject var1) {
        if (!var1.has("uv")) {
            return null;
        }

        JsonArray var2 = JsonHelper.getArray(var1, "uv");
        if (var2.size() != 4) {
            throw new JsonParseException("Expected 4 uv values, found: " + var2.size());
        }

        float[] var3 = new float[4];

        for (int var4 = 0; var4 < var3.length; var4++) {
            var3[var4] = JsonHelper.asFloat(var2.get(var4), "uv[" + var4 + "]");
        }

        return var3;
    }
}

