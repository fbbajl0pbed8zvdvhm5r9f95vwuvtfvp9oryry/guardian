package net.minecraft.util.math;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BlockPos__15871338 implements Iterable {
    BlockPos__15871338(BlockPos var1, BlockPos var2) {
        this.f_59417740 = var1;
        this.f_39573323 = var2;
    }

    @Override
    public Iterator iterator() {
        return new BlockPos__15871338__62238112(this);
    }
}

