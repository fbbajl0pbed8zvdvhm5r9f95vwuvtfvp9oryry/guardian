package net.minecraft.nbt;

import java.util.concurrent.Callable;

class NbtCompound__2912937 implements Callable<String> {
    NbtCompound__2912937(NbtCompound var1, String var2) {
        this.f_6687972 = var1;
        this.f_7057697 = var2;
    }

    public String call() {
        return NbtElement.TYPE_NAMES[((NbtElement)NbtCompound.getTags(this.f_6687972).get(this.f_7057697)).getType()];
    }
}

