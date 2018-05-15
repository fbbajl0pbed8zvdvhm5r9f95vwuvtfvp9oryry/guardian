package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_95186084 extends C_41040413 {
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
    protected String m_24876418(String string, NbtCompound nbtCompound) {
        if (Objects.equals(string, "minecraft:cod_mob")) {
            return "minecraft:cod";
        } else {
            return Objects.equals(string, "minecraft:salmon_mob") ? "minecraft:salmon" : string;
        }
    }
}

