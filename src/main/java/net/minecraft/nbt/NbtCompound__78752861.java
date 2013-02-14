package net.minecraft.nbt;

import java.util.concurrent.Callable;

class NbtCompound__78752861 implements Callable<String> {
    NbtCompound__78752861(NbtCompound var1, int var2) {
        this.f_73476041 = var1;
        this.f_63254669 = var2;
    }

    public String call() {
        return NbtElement.TYPE_NAMES[this.f_63254669];
    }
}

