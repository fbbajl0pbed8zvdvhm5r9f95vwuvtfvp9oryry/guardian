package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

class World__34853221 implements Callable<String> {
    World__34853221(World var1, int var2) {
        this.f_23041933 = var1;
        this.f_26014293 = var2;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)",
                this.f_26014293,
                Block.BY_ID[this.f_26014293].getTranslationKey(),
                Block.BY_ID[this.f_26014293].getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + this.f_26014293;
        }
    }
}

