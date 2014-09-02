package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.World;

class class_4607 implements Callable {
    class_4607(World var1) {
        this.field_4564 = var1;
    }

    public String call() {
        return this.field_4564.chunkProvider.getChunkProviderName();
    }
}

