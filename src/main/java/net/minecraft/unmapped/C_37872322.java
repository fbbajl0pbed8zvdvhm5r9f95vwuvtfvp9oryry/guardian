package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_37872322 extends DataFix {
    public C_37872322(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:wolf".equals(nbtCompound.getString("id")) && nbtCompound.contains("CollarColor", 99)) {
            nbtCompound.putByte("CollarColor", (byte)(15 - nbtCompound.getInt("CollarColor")));
        }

        return nbtCompound;
    }
}

