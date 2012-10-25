package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

class ExpectedNbtTypeProvider implements Callable {
    ExpectedNbtTypeProvider(NbtCompound var1, int var2) {
        this.nbt = var1;
        this.expected = var2;
    }

    public String call() {
        return NbtElement.TYPES[this.expected];
    }
}

