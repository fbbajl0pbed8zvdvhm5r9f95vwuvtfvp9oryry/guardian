package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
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

    public C_3880928(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityCodSalmonFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_1505701(String string, Dynamic<?> dynamic) {
        return Pair.of(f_8470957.getOrDefault(string, string), dynamic);
    }
}

