package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_6106848 extends DataFix {
    public C_6106848(int i) {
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
            nbtCompound.put("blockState", C_2770879.m_4384087(i << 4 | j));
        }

        return nbtCompound;
    }
}

