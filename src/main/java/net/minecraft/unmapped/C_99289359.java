package net.minecraft.unmapped;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_99289359 extends C_41040413 {
    public C_99289359(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityPufferfishRenameFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
        return Objects.equals("minecraft:puffer_fish", string) ? "minecraft:pufferfish" : string;
    }
}

