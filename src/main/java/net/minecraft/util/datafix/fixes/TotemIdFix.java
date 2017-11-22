package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class TotemIdFix extends DataFix {
    public TotemIdFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:totem".equals(nbtCompound.getString("id"))) {
            nbtCompound.putString("id", "minecraft:totem_of_undying");
        }

        return nbtCompound;
    }
}

