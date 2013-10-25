package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.world.World;

class SourceBlockTypeProvider implements Callable {
    SourceBlockTypeProvider(World var1, Block var2) {
        this.world = var1;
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

