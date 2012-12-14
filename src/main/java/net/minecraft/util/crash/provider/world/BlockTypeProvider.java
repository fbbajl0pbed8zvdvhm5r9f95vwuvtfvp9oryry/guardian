package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class BlockTypeProvider implements Callable {
    BlockTypeProvider(int var1) {
        this.id = var1;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.id, Block.BLOCKS[this.id].getTranslationKey(), Block.BLOCKS[this.id].getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.id;
        }
    }
}

