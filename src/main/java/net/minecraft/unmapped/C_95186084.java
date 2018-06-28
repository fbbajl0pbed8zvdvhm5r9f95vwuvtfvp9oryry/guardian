package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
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

    public C_95186084(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityCodSalmonFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic) {
        return Pair.of(f_76672379.getOrDefault(string, string), dynamic);
    }
}

