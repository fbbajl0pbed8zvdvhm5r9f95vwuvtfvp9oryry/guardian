package net.minecraft.util.math;

import java.util.Iterator;

final class BlockPos__41112112 implements Iterable {
    BlockPos__41112112(BlockPos var1, BlockPos var2) {
        this.f_90753719 = var1;
        this.f_39117103 = var2;
    }

    @Override
    public Iterator iterator() {
        return new BlockPos__41112112__42484214(this);
    }
}

