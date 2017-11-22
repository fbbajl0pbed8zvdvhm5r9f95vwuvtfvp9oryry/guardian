package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_81127337 extends DataFix {
    public C_81127337(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:piston".equals(string)) {
            int i = nbtCompound.getInt("blockId");
            nbtCompound.remove("blockId");
            int j = nbtCompound.getInt("blockData") & 15;
            nbtCompound.remove("blockData");
            nbtCompound.put("blockState", C_80754635.m_46884624(i << 4 | j));
        }

        return nbtCompound;
    }
}

