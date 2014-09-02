package net.minecraft;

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
import net.minecraft.client.Variant;
import net.minecraft.client.render.model.json.ModelVariantMap;
import net.minecraft.util.JsonHelper;

@Environment(EnvType.CLIENT)
public class class_2450 implements JsonDeserializer {
    public ModelVariantMap deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        List var5 = this.method_10031(var3, var4);
        return new ModelVariantMap((Collection)var5);
    }

    protected List method_10031(JsonDeserializationContext var1, JsonObject var2) {
        JsonObject var3 = JsonHelper.getObject(var2, "variants");
        ArrayList var4 = Lists.newArrayList();

        for (Entry var6 : var3.entrySet()) {
            var4.add(this.method_10032(var1, var6));
        }

        return var4;
    }

    protected class_2454 method_10032(JsonDeserializationContext var1, Entry var2) {
        String var3 = (String)var2.getKey();
        ArrayList var4 = Lists.newArrayList();
        JsonElement var5 = (JsonElement)var2.getValue();
        if (var5.isJsonArray()) {
            for (JsonElement var7 : var5.getAsJsonArray()) {
                var4.add((Variant)var1.deserialize(var7, Variant.class));
            }
        } else {
            var4.add((Variant)var1.deserialize(var5, Variant.class));
        }

        return new class_2454(var3, var4);
    }
}

