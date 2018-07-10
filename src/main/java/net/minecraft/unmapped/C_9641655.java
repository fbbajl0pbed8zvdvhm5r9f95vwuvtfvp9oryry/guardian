package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public enum C_9641655 {
    f_1619999("bitmap", C_6283012.C_3681099::m_8547453),
    f_8913894("ttf", C_3133390.C_6697334::m_7869889),
    f_4406676("legacy_unicode", C_3716885.C_1486859::m_7582560);

    private static final Map<String, C_9641655> f_6795245 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (C_9641655 c_9641655 : values()) {
            hashMap.put(c_9641655.f_3159373, c_9641655);
        }
    });
    private final String f_3159373;
    private final Function<JsonObject, C_5410101> f_2301517;

    C_9641655(String string, Function<JsonObject, C_5410101> function) {
        this.f_3159373 = string;
        this.f_2301517 = function;
    }

    public static C_9641655 m_0652664(String string) {
        C_9641655 c_9641655 = f_6795245.get(string);
        if (c_9641655 == null) {
            throw new IllegalArgumentException("Invalid type: " + string);
        } else {
            return c_9641655;
        }
    }

    public C_5410101 m_6335352(JsonObject jsonObject) {
        return this.f_2301517.apply(jsonObject);
    }
}

