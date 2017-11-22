package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;

public abstract class DataFix {
    private final int f_4219703;

    public DataFix(int i) {
        this.f_4219703 = i;
    }

    public final int getVersion() {
        return this.f_4219703;
    }

    public abstract NbtCompound run(NbtCompound nbtCompound);
}

