package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_37872322 extends C_44893374 {
    public C_37872322(int i, boolean bl) {
        super(i, bl, "EntityWolfColorFix", C_17592268.f_06849254, "minecraft:wolf");
    }

    public NbtCompound m_27539649(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CollarColor", 99)) {
            nbtCompound.putByte("CollarColor", (byte)(15 - nbtCompound.getInt("CollarColor")));
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return c_32811432.m_57521111(c_82644596, this.m_27539649(c_32811432.m_13619890(c_82644596)));
    }
}

