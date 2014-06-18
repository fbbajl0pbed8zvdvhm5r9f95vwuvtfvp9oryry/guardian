package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Serializer implements JsonDeserializer {
    public BlockModelDefinition deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        List var5 = this.deserializeVariants(var4);
        return new BlockModelDefinition((Collection)var5);
    }

    protected List deserializeVariants(JsonObject var1) {
        JsonObject var2 = JsonUtils.getJsonObject(var1, "variants");
        ArrayList var3 = Lists.newArrayList();

        for (Entry var5 : var2.entrySet()) {
            var3.add(this.deserializeVariant(var5));
        }

        return var3;
    }

    protected BlockModelDefinition__Variant deserializeVariant(Entry var1) {
        JsonObject var2 = JsonUtils.asJsonObject((JsonElement)var1.getValue(), "BlockModelDefinition.Variant");
        String var3 = (String)var1.getKey();
        String var4 = this.deserializeModelPath(var2);
        ModelRotation var5 = this.deserializeModelRotation(var2);
        boolean var6 = this.deserializeUvLock(var2);
        return new BlockModelDefinition__Variant(var3, this.deserializeId(var4), var5, var6);
    }

    private Identifier deserializeId(String var1) {
        Identifier var2 = new Identifier(var1);
        return new Identifier(var2.getNamespace(), "block/" + var2.getPath());
    }

    private boolean deserializeUvLock(JsonObject var1) {
        return JsonUtils.getBooleanOrDefault(var1, "uvlock", false);
    }

    protected ModelRotation deserializeModelRotation(JsonObject var1) {
        int var2 = JsonUtils.getIntegerOrDefault(var1, "x", 0);
        int var3 = JsonUtils.getIntegerOrDefault(var1, "y", 0);
        ModelRotation var4 = ModelRotation.by(var2, var3);
        if (var4 == null) {
            throw new JsonParseException("Invalid BlockModelRotation x: " + var2 + ", y: " + var3);
        } else {
            return var4;
        }
    }

    protected String deserializeModelPath(JsonObject var1) {
        return JsonUtils.getString(var1, "model");
    }
}

