package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

class World__4154336 implements Callable {
    World__4154336(World var1, Block var2) {
        this.f_7970756 = var1;
        this.f_6952302 = var2;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)", Block.getId(this.f_6952302), this.f_6952302.getTranslationKey(), this.f_6952302.getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + Block.getId(this.f_6952302);
        }
    }
}

