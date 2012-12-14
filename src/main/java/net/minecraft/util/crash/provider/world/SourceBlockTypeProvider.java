package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.world.World;

class SourceBlockTypeProvider implements Callable {
    SourceBlockTypeProvider(World var1, int var2) {
        this.world = var1;
        this.id = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.id, Block.BLOCKS[this.id].getTranslationKey(), Block.BLOCKS[this.id].getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.id;
        }
    }
}

