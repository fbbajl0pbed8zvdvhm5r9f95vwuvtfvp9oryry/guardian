package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

class class_4879 implements Callable {
    class_4879(NbtCompound var1, String var2) {
        this.field_5259 = var1;
        this.field_5258 = var2;
    }

    public String call() {
        return NbtElement.TYPES[((NbtElement)NbtCompound.method_4384(this.field_5259).get(this.field_5258)).getType()];
    }
}

