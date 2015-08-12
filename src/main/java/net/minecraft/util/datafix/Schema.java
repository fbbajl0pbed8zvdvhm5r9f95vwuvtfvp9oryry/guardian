package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;

public interface Schema {
    NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i);
}

