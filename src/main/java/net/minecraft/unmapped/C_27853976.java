package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.Objects;

public class C_27853976 extends C_03796939 {
    public static final Map<String, String> f_42019318 = ImmutableMap.<String, String>builder()
        .put("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg")
        .build();

    public C_27853976(Schema schema, boolean bl) {
        super("EntityRavagerRenameFix", schema, bl);
    }

    @Override
    protected String m_42427979(String string) {
        return Objects.equals("minecraft:illager_beast", string) ? "minecraft:ravager" : string;
    }
}

