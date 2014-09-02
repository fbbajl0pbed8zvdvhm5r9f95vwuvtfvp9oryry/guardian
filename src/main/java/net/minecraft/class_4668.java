package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;

class class_4668 implements Callable {
    class_4668(BlockEntity var1) {
        this.field_5665 = var1;
    }

    public String call() {
        int var1 = Block.getIdByBlock(this.field_5665.world.getBlockState(this.field_5665.pos).getBlock());

        try {
            return String.format("ID #%d (%s // %s)", var1, Block.getById(var1).getTranslationKey(), Block.getById(var1).getClass().getCanonicalName());
        } catch (Throwable var3) {
            return "ID #" + var1;
        }
    }
}

