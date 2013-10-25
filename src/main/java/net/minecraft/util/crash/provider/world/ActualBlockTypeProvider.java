package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;

class ActualBlockTypeProvider implements Callable {
    ActualBlockTypeProvider(BlockEntity var1) {
        this.blockEntity = var1;
    }

    public String call() {
        int var1 = Block.getIdByBlock(this.blockEntity.world.getBlock(this.blockEntity.x, this.blockEntity.y, this.blockEntity.z));

        try {
            return String.format("ID #%d (%s // %s)", var1, Block.getById(var1).getTranslationKey(), Block.getById(var1).getClass().getCanonicalName());
        } catch (Throwable var3) {
            return "ID #" + var1;
        }
    }
}

