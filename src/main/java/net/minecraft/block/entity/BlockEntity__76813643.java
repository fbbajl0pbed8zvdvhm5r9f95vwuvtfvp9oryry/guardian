package net.minecraft.block.entity;

import java.util.concurrent.Callable;

class BlockEntity__76813643 implements Callable<String> {
    BlockEntity__76813643(BlockEntity var1) {
        this.f_49830291 = var1;
    }

    public String call() {
        return (String)BlockEntity.getBlockToId().get(this.f_49830291.getClass()) + " // " + this.f_49830291.getClass().getCanonicalName();
    }
}

