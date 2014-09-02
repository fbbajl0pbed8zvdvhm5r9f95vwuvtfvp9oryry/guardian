package net.minecraft.util;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import java.util.HashMap;
import java.util.Locale;
import net.minecraft.class_4974;

public class LowercaseEnumTypeAdapterFactory implements TypeAdapterFactory {
    @Override
    public TypeAdapter create(Gson var1, TypeToken var2) {
        Class var3 = var2.getRawType();
        if (!var3.isEnum()) {
            return null;
        }

        HashMap var4 = Maps.newHashMap();

        for (Object var8 : var3.getEnumConstants()) {
            var4.put(this.getKey(var8), var8);
        }

        return new class_4974(this, var4);
    }

    private String getKey(Object var1) {
        return var1 instanceof Enum ? ((Enum)var1).name().toLowerCase(Locale.US) : var1.toString().toLowerCase(Locale.US);
    }
}

