package net.minecraft.nbt;

import java.util.concurrent.Callable;

class NbtCompound__5880660 implements Callable<String> {
    NbtCompound__5880660(NbtCompound var1, int var2) {
        this.f_1538263 = var1;
        this.f_8162622 = var2;
    }

    public String call() {
        return NbtElement.TYPE_NAMES[this.f_8162622];
    }
}

