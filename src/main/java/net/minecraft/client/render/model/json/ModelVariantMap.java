package net.minecraft.client.render.model.json;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2450;
import net.minecraft.class_2451;
import net.minecraft.class_2453;
import net.minecraft.class_2454;
import net.minecraft.client.Variant;

@Environment(EnvType.CLIENT)
public class ModelVariantMap {
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(ModelVariantMap.class, new class_2450())
        .registerTypeAdapter(Variant.class, new class_2453())
        .create();
    private final Map map = Maps.newHashMap();

    public static ModelVariantMap fromReader(Reader var0) {
        return GSON.fromJson(var0, ModelVariantMap.class);
    }

    public ModelVariantMap(Collection var1) {
        for (class_2454 var3 : var1) {
            this.map.put(class_2454.method_10044(var3), var3);
        }
    }

    public ModelVariantMap(List var1) {
        for (ModelVariantMap var3 : var1) {
            this.map.putAll(var3.map);
        }
    }

    public class_2454 method_10030(String var1) {
        class_2454 var2 = (class_2454)this.map.get(var1);
        if (var2 == null) {
            throw new class_2451(this);
        } else {
            return var2;
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof ModelVariantMap) {
            ModelVariantMap var2 = (ModelVariantMap)var1;
            return this.map.equals(var2.map);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.map.hashCode();
    }
}

