package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Objects;

public class C_99289359 extends C_57468525 {
    public static final Map<String, String> f_92121447 = ImmutableMap.<String, String>builder()
        .put("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg")
        .build();

    public C_99289359(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityPufferfishRenameFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic) {
        return Pair.of(Objects.equals("minecraft:puffer_fish", string) ? "minecraft:pufferfish" : string, dynamic);
    }
}

