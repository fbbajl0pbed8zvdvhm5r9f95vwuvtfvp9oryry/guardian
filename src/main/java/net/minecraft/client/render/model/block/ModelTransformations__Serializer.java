package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ModelTransformations__Serializer implements JsonDeserializer {
    public ModelTransformations deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        ModelTransformation var5 = ModelTransformation.NONE;
        ModelTransformation var6 = ModelTransformation.NONE;
        ModelTransformation var7 = ModelTransformation.NONE;
        ModelTransformation var8 = ModelTransformation.NONE;
        if (var4.has("thirdperson")) {
            var5 = var3.deserialize(var4.get("thirdperson"), ModelTransformation.class);
        }

        if (var4.has("firstperson")) {
            var6 = var3.deserialize(var4.get("firstperson"), ModelTransformation.class);
        }

        if (var4.has("head")) {
            var7 = var3.deserialize(var4.get("head"), ModelTransformation.class);
        }

        if (var4.has("gui")) {
            var8 = var3.deserialize(var4.get("gui"), ModelTransformation.class);
        }

        return new ModelTransformations(var5, var6, var7, var8);
    }
}

