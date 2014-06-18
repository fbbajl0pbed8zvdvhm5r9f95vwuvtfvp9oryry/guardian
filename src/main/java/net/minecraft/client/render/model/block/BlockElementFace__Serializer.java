package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class BlockElementFace__Serializer implements JsonDeserializer {
    public BlockElementFace deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Direction var5 = this.deserializeCullFace(var4);
        int var6 = this.deserializeTintIndex(var4);
        float[] var7 = this.deserializeCoordinates(var4);
        String var8 = this.deserializeTexture(var4);
        int var9 = this.deserializeRotation(var4);
        return new BlockElementFace(var5, var6, var8, var7, var9);
    }

    protected int deserializeTintIndex(JsonObject var1) {
        return JsonUtils.getIntegerOrDefault(var1, "tintindex", -1);
    }

    private String deserializeTexture(JsonObject var1) {
        return JsonUtils.getString(var1, "texture");
    }

    protected int deserializeRotation(JsonObject var1) {
        int var2 = JsonUtils.getIntegerOrDefault(var1, "rotation", 0);
        if (var2 >= 0 && var2 % 90 == 0 && var2 / 90 <= 3) {
            return var2;
        } else {
            throw new JsonParseException("Invalid rotation " + var2 + " found, only 0/90/180/270 allowed");
        }
    }

    private float[] deserializeCoordinates(JsonObject var1) {
        JsonArray var2 = JsonUtils.getJsonArray(var1, "uv");
        if (var2.size() != 4) {
            throw new JsonParseException("Expected 4 uv values, found: " + var2.size());
        }

        float[] var3 = new float[4];

        for (int var4 = 0; var4 < var3.length; var4++) {
            var3[var4] = JsonUtils.asFloat(var2.get(var4), "uv[" + var4 + "]");
        }

        return var3;
    }

    private Direction deserializeCullFace(JsonObject var1) {
        String var2 = JsonUtils.getStringOrDefault(var1, "cullface", "");
        return Direction.byKey(var2);
    }
}

