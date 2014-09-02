package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.Transformation;

@Environment(EnvType.CLIENT)
class class_2463 implements JsonDeserializer {
    public class_4801 deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Transformation var5 = Transformation.DEFAULT;
        Transformation var6 = Transformation.DEFAULT;
        Transformation var7 = Transformation.DEFAULT;
        Transformation var8 = Transformation.DEFAULT;
        if (var4.has("thirdperson")) {
            var5 = var3.deserialize(var4.get("thirdperson"), Transformation.class);
        }

        if (var4.has("firstperson")) {
            var6 = var3.deserialize(var4.get("firstperson"), Transformation.class);
        }

        if (var4.has("head")) {
            var7 = var3.deserialize(var4.get("head"), Transformation.class);
        }

        if (var4.has("gui")) {
            var8 = var3.deserialize(var4.get("gui"), Transformation.class);
        }

        return new class_4801(var5, var6, var7, var8);
    }
}

