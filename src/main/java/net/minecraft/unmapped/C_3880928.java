package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_3880928 extends C_5079365 {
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
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        if (Objects.equals(string, "minecraft:cod_mob")) {
            return "minecraft:cod";
        } else {
            return Objects.equals(string, "minecraft:salmon_mob") ? "minecraft:salmon" : string;
        }
    }
}

