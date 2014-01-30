package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;

class BlockPos__41112112__4044672 extends AbstractIterator {
    private BlockPos pos;

    BlockPos__41112112__4044672(BlockPos__8869469 var1) {
        this.f_7612276 = var1;
        this.pos = null;
    }

    protected BlockPos computeNext() {
        if (this.pos == null) {
            this.pos = this.f_7612276.f_2943071;
            return this.pos;
        }

        if (this.pos.equals(this.f_7612276.f_4222622)) {
            return (BlockPos)this.endOfData();
        }

        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        if (var1 < this.f_7612276.f_4222622.getX()) {
            var1++;
        } else if (var2 < this.f_7612276.f_4222622.getY()) {
            var1 = this.f_7612276.f_2943071.getX();
            var2++;
        } else if (var3 < this.f_7612276.f_4222622.getZ()) {
            var1 = this.f_7612276.f_2943071.getX();
            var2 = this.f_7612276.f_2943071.getY();
            var3++;
        }

        this.pos = new BlockPos(var1, var2, var3);
        return this.pos;
    }
}

