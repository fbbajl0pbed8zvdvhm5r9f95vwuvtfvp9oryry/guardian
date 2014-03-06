package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Serializer implements JsonDeserializer {
    public BlockModelDefinition deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        ArrayList var5 = Lists.newArrayList();

        for (Entry var7 : JsonUtils.getJsonObject(var4, "variants").entrySet()) {
            String var8 = (String)var7.getKey();
            JsonObject var9 = ((JsonElement)var7.getValue()).getAsJsonObject();
            String var10 = JsonUtils.getString(var9, "model");
            int var11 = JsonUtils.getIntegerOrDefault(var9, "x", 0);
            int var12 = JsonUtils.getIntegerOrDefault(var9, "y", 0);
            ModelRotation var13 = ModelRotation.by(var11, var12);
            if (var13 == null) {
                throw new JsonParseException("Invalid BlockRotation x: " + var11 + ", y: " + var12);
            }

            var5.add(new BlockModelDefinition__Variant(var8, var10, var13));
        }

        return new BlockModelDefinition(var5);
    }
}

