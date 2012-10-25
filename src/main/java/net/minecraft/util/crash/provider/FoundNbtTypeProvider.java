package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

class FoundNbtTypeProvider implements Callable {
    FoundNbtTypeProvider(NbtCompound var1, String var2) {
        this.nbt = var1;
        this.found = var2;
    }

    public String call() {
        return NbtElement.TYPES[((NbtElement)NbtCompound.method_4384(this.nbt).get(this.found)).getType()];
    }
}

