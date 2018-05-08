package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_23486015 extends C_44893374 {
    public C_23486015(int i, boolean bl) {
        super(i, bl, "BlockEntityBannerColorFix", C_17592268.f_52617100, "minecraft:banner");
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
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return c_32811432.m_57521111(c_82644596, this.m_67329639(c_32811432.m_13619890(c_82644596)));
    }
}

