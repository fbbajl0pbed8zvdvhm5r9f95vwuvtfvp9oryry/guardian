package net.minecraft.util.math;

import java.util.Iterator;

final class BlockPos__8869469 implements Iterable {
    BlockPos__8869469(BlockPos var1, BlockPos var2) {
        this.f_2943071 = var1;
        this.f_4222622 = var2;
    }

    @Override
    public Iterator iterator() {
        return new BlockPos__41112112__4044672(this);
    }
}

