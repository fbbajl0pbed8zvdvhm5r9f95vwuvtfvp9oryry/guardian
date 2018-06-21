package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;

public class C_99289359 extends C_57468525 {
    public static final Map<String, String> f_92121447 = ImmutableMap.<String, String>builder()
        .put("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg")
        .build();

    public C_99289359(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityPufferfishRenameFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        return C_16692459.m_80240729(Objects.equals("minecraft:puffer_fish", string) ? "minecraft:pufferfish" : string, c_22499196);
    }
}

