package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

class World__4154336 implements Callable<String> {
    World__4154336(World var1, int var2) {
        this.f_7970756 = var1;
        this.f_6952302 = var2;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)", this.f_6952302, Block.BY_ID[this.f_6952302].getTranslationKey(), Block.BY_ID[this.f_6952302].getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + this.f_6952302;
        }
    }
}

