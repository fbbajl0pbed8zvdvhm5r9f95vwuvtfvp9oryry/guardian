package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ShulkerColorFix implements DataFix {
    @Override
    public int getVersion() {
        return 808;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:shulker".equals(nbtCompound.getString("id")) && !nbtCompound.contains("Color", 99)) {
            nbtCompound.putByte("Color", (byte)10);
        }

        return nbtCompound;
    }
}

