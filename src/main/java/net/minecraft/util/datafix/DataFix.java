package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;

public abstract class DataFix {
    private final int f_65649319;

    public DataFix(int i) {
        this.f_65649319 = i;
    }

    public final int getVersion() {
        return this.f_65649319;
    }

    public abstract NbtCompound run(NbtCompound nbtCompound);
}

