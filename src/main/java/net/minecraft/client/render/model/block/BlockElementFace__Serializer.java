package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockElementFace__Serializer implements JsonDeserializer {
    public BlockElementFace deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = JsonUtils.getStringOrDefault(var4, "textureFacing", "down");
        int var6 = JsonUtils.getIntegerOrDefault(var4, "rotation", 0);
        TextureCoordinates var7 = new TextureCoordinates(JsonUtils.getJsonArray(var4, "uv"), var5, var6 % 360);
        boolean var8 = JsonUtils.getBooleanOrDefault(var4, "tint", false);
        boolean var9 = JsonUtils.getBooleanOrDefault(var4, "overlay", false);
        boolean var10 = JsonUtils.getBooleanOrDefault(var4, "tintOverlay", false);
        boolean var11 = JsonUtils.getBooleanOrDefault(var4, "cull", true);
        return new BlockElementFace(var7, var8, var9, var10, var11);
    }
}

