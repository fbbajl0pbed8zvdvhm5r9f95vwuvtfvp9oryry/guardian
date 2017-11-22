package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ShulkerBoxColorFix extends DataFix {
    public ShulkerBoxColorFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:shulker".equals(nbtCompound.getString("id"))) {
            nbtCompound.remove("Color");
        }

        return nbtCompound;
    }
}

