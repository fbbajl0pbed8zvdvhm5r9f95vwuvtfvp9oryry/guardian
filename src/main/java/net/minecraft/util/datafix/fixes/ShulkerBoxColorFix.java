package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ShulkerBoxColorFix implements DataFix {
    @Override
    public int getVersion() {
        return 813;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:shulker".equals(nbtCompound.getString("id"))) {
            nbtCompound.remove("Color");
        }

        return nbtCompound;
    }
}

