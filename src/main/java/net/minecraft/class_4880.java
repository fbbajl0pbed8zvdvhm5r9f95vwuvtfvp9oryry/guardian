package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

class class_4880 implements Callable {
    class_4880(NbtCompound var1, int var2) {
        this.field_5261 = var1;
        this.field_5260 = var2;
    }

    public String call() {
        return NbtElement.TYPES[this.field_5260];
    }
}

