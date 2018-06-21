package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;

public class C_8294997 extends C_5079365 {
    public static final Map<String, String> f_4782304 = ImmutableMap.<String, String>builder()
        .put("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg")
        .build();

    public C_8294997(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityPufferfishRenameFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        return C_3327223.m_4516495(Objects.equals("minecraft:puffer_fish", string) ? "minecraft:pufferfish" : string, c_8215692);
    }
}

