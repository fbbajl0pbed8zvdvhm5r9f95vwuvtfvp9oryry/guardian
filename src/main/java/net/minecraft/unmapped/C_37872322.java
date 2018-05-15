package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_37872322 extends C_44893374 {
    public C_37872322(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityWolfColorFix", C_17592268.f_06849254, "minecraft:wolf");
    }

    public NbtCompound m_27539649(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CollarColor", 99)) {
            nbtCompound.putByte("CollarColor", (byte)(15 - nbtCompound.getInt("CollarColor")));
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_27539649);
    }
}

