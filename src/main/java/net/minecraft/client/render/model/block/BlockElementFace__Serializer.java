package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
        String var7 = this.deserializeTexture(var4);
        BlockElementTexture var8 = var3.deserialize(var4, BlockElementTexture.class);
        return new BlockElementFace(var5, var6, var7, var8);
    }

    protected int deserializeTintIndex(JsonObject var1) {
        return JsonUtils.getIntegerOrDefault(var1, "tintindex", -1);
    }

    private String deserializeTexture(JsonObject var1) {
        return JsonUtils.getString(var1, "texture");
    }

    private Direction deserializeCullFace(JsonObject var1) {
        String var2 = JsonUtils.getStringOrDefault(var1, "cullface", "");
        return Direction.byKey(var2);
    }
}

