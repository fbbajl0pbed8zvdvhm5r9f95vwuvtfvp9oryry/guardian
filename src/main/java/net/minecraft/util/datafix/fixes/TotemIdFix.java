package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class TotemIdFix implements DataFix {
    @Override
    public int getVersion() {
        return 820;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:totem".equals(nbtCompound.getString("id"))) {
            nbtCompound.putString("id", "minecraft:totem_of_undying");
        }

        return nbtCompound;
    }
}

