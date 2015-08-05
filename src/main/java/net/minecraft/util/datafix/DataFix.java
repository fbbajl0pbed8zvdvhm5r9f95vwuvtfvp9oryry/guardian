package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;

public interface DataFix {
    int getVersion();

    NbtCompound run(NbtCompound nbtCompound);
}

