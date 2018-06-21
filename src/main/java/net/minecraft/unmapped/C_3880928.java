package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;

public class C_3880928 extends C_5079365 {
    public static final Map<String, String> f_8470957 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob", "minecraft:salmon")
        .put("minecraft:cod_mob", "minecraft:cod")
        .build();
    public static final Map<String, String> f_6160966 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg")
        .put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg")
        .build();

    public C_3880928(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityCodSalmonFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        return C_3327223.m_4516495(f_8470957.getOrDefault(string, string), c_8215692);
    }
}

