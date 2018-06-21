package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;

public class C_95186084 extends C_57468525 {
    public static final Map<String, String> f_76672379 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob", "minecraft:salmon")
        .put("minecraft:cod_mob", "minecraft:cod")
        .build();
    public static final Map<String, String> f_28038712 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg")
        .put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg")
        .build();

    public C_95186084(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityCodSalmonFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        return C_16692459.m_80240729(f_76672379.getOrDefault(string, string), c_22499196);
    }
}

