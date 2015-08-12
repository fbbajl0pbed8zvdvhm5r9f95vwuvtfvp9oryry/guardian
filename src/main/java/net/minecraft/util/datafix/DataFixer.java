package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;

public interface DataFixer {
    NbtCompound run(TypeReference typeReference, NbtCompound nbtCompound, int i);
}

