package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public enum C_75662594 {
    BITMAP("bitmap", C_00334684.C_08493715::m_00934090),
    TTF("ttf", C_21274231.C_88146380::m_14352117),
    LEGACY_UNICODE("legacy_unicode", C_76617746.C_82072875::m_96410724);

    private static final Map<String, C_75662594> f_73382304 = Utils.make(Maps.newHashMap(), hashMap -> {
        for (C_75662594 c_75662594 : values()) {
            hashMap.put(c_75662594.f_39015690, c_75662594);
        }
    });
    private final String f_39015690;
    private final Function<JsonObject, C_57062284> f_47877232;

    C_75662594(String string, Function<JsonObject, C_57062284> function) {
        this.f_39015690 = string;
        this.f_47877232 = function;
    }

    public static C_75662594 m_69215988(String string) {
        C_75662594 c_75662594 = f_73382304.get(string);
        if (c_75662594 == null) {
            throw new IllegalArgumentException("Invalid type: " + string);
        } else {
            return c_75662594;
        }
    }

    public C_57062284 m_10805899(JsonObject jsonObject) {
        return this.f_47877232.apply(jsonObject);
    }
}

