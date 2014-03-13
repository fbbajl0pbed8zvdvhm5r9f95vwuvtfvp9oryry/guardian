package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModel__Serializer implements JsonDeserializer {
    public BlockModel deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        if (!var4.has("elements")) {
            throw new JsonParseException("Invalid model: Could not find a list of elements.");
        }

        boolean var5 = JsonUtils.getBooleanOrDefault(var4, "useAmbientOcclusion", true);
        boolean var6 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetX", false);
        boolean var7 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetY", false);
        boolean var8 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetZ", false);
        boolean var9 = JsonUtils.getBooleanOrDefault(var4, "inventoryRender3D", true);
        JsonArray var10 = JsonUtils.getJsonArray(var4, "elements");
        ArrayList var11 = Lists.newArrayList();

        for (JsonElement var13 : var10) {
            var11.add((BlockElement)var3.deserialize(var13, BlockElement.class));
        }

        return new BlockModel(var5, var6, var7, var8, var9, var11);
    }
}

