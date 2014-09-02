package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.world.World;

class class_4605 implements Callable {
    class_4605(World var1, Block var2) {
        this.field_4562 = var1;
        this.field_7177 = var2;
    }

    public String call() {
        try {
            return String.format(
                "ID #%d (%s // %s)", Block.getIdByBlock(this.field_7177), this.field_7177.getTranslationKey(), this.field_7177.getClass().getCanonicalName()
            );
        } catch (Throwable var2) {
            return "ID #" + Block.getIdByBlock(this.field_7177);
        }
    }
}

