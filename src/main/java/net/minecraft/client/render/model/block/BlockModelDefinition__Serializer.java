package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Serializer implements JsonDeserializer {
    public BlockModelDefinition deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        List var5 = this.deserializeVariants(var3, var4);
        return new BlockModelDefinition((Collection)var5);
    }

    protected List deserializeVariants(JsonDeserializationContext var1, JsonObject var2) {
        JsonObject var3 = JsonUtils.getJsonObject(var2, "variants");
        ArrayList var4 = Lists.newArrayList();

        for (Entry var6 : var3.entrySet()) {
            var4.add(this.deserializeVariant(var1, var6));
        }

        return var4;
    }

    protected BlockModelDefinition__MultiVariant deserializeVariant(JsonDeserializationContext var1, Entry var2) {
        String var3 = (String)var2.getKey();
        ArrayList var4 = Lists.newArrayList();
        JsonElement var5 = (JsonElement)var2.getValue();
        if (var5.isJsonArray()) {
            for (JsonElement var7 : var5.getAsJsonArray()) {
                var4.add((BlockModelDefinition__Variant)var1.deserialize(var7, BlockModelDefinition__Variant.class));
            }
        } else {
            var4.add((BlockModelDefinition__Variant)var1.deserialize(var5, BlockModelDefinition__Variant.class));
        }

        return new BlockModelDefinition__MultiVariant(var3, var4);
    }
}

