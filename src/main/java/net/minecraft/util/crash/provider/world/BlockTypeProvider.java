package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class BlockTypeProvider implements Callable {
    BlockTypeProvider(int var1, Block var2) {
        this.id = var1;
        this.field_8858 = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.id, this.field_8858.getTranslationKey(), this.field_8858.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.id;
        }
    }
}

