package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.entity.BlockEntity;

class BlockEntityNameProvider implements Callable {
    BlockEntityNameProvider(BlockEntity var1) {
        this.blockEntity = var1;
    }

    public String call() {
        return (String)BlockEntity.method_4217().get(this.blockEntity.getClass()) + " // " + this.blockEntity.getClass().getCanonicalName();
    }
}

