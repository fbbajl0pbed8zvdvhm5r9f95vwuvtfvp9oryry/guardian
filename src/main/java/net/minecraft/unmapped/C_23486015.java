package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_23486015 extends C_44893374 {
    public C_23486015(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityBannerColorFix", C_17592268.f_52617100, "minecraft:banner");
    }

    public NbtCompound m_67329639(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Base", 99)) {
            nbtCompound.putInt("Base", 15 - nbtCompound.getInt("Base"));
        }

        if (nbtCompound.contains("Patterns", 9)) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                nbtCompound2.putInt("Color", 15 - nbtCompound2.getInt("Color"));
            }
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_67329639);
    }
}

