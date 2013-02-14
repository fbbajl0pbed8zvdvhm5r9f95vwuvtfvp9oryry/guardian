package net.minecraft.block.entity;

import java.util.concurrent.Callable;

class BlockEntity__3121119 implements Callable<String> {
    BlockEntity__3121119(BlockEntity var1) {
        this.f_4265458 = var1;
    }

    public String call() {
        return (String)BlockEntity.getBlockToId().get(this.f_4265458.getClass()) + " // " + this.f_4265458.getClass().getCanonicalName();
    }
}

