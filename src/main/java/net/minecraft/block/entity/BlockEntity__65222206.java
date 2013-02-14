package net.minecraft.block.entity;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

class BlockEntity__65222206 implements Callable<String> {
    BlockEntity__65222206(BlockEntity var1) {
        this.anonBlockEntity = var1;
    }

    public String call() {
        int var1 = this.anonBlockEntity.world.getBlock(this.anonBlockEntity.x, this.anonBlockEntity.y, this.anonBlockEntity.z);

        try {
            return String.format("ID #%d (%s // %s)", var1, Block.BY_ID[var1].getTranslationKey(), Block.BY_ID[var1].getClass().getCanonicalName());
        } catch (Throwable var3) {
            return "ID #" + var1;
        }
    }
}

