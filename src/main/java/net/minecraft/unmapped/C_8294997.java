package net.minecraft.unmapped;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_8294997 extends C_1743393 {
    public C_8294997(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityPufferfishRenameFix";
    }

    @Override
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        return Objects.equals("minecraft:puffer_fish", string) ? "minecraft:pufferfish" : string;
    }
}

