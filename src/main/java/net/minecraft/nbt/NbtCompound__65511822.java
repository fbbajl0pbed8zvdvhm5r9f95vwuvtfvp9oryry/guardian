package net.minecraft.nbt;

import java.util.concurrent.Callable;

class NbtCompound__65511822 implements Callable<String> {
    NbtCompound__65511822(NbtCompound var1, String var2) {
        this.f_54537338 = var1;
        this.f_46793302 = var2;
    }

    public String call() {
        return NbtElement.TYPE_NAMES[((NbtElement)NbtCompound.getTags(this.f_54537338).get(this.f_46793302)).getType()];
    }
}

