package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class C_95186084 extends C_03796939 {
    public static final Map<String, String> f_76672379 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob", "minecraft:salmon")
        .put("minecraft:cod_mob", "minecraft:cod")
        .build();
    public static final Map<String, String> f_28038712 = ImmutableMap.<String, String>builder()
        .put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg")
        .put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg")
        .build();

    public C_95186084(Schema schema, boolean bl) {
        super("EntityCodSalmonFix", schema, bl);
    }

    @Override
    protected String m_42427979(String string) {
        return f_76672379.getOrDefault(string, string);
    }
}

