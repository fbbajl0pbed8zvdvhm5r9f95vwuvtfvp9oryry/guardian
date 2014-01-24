package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

class World__34853221 implements Callable {
    World__34853221(World var1, Block var2) {
        this.f_23041933 = var1;
        this.f_26014293 = var2;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)", Block.getId(this.f_26014293), this.f_26014293.getTranslationKey(), this.f_26014293.getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + Block.getId(this.f_26014293);
        }
    }
}

