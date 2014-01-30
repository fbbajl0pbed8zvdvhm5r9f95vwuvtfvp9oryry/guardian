package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;

class BlockPos__41112112__42484214 extends AbstractIterator {
    private BlockPos pos;

    BlockPos__41112112__42484214(BlockPos__41112112 var1) {
        this.f_21397231 = var1;
        this.pos = null;
    }

    protected BlockPos computeNext() {
        if (this.pos == null) {
            this.pos = this.f_21397231.f_90753719;
            return this.pos;
        }

        if (this.pos.equals(this.f_21397231.f_39117103)) {
            return (BlockPos)this.endOfData();
        }

        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        if (var1 < this.f_21397231.f_39117103.getX()) {
            var1++;
        } else if (var2 < this.f_21397231.f_39117103.getY()) {
            var1 = this.f_21397231.f_90753719.getX();
            var2++;
        } else if (var3 < this.f_21397231.f_39117103.getZ()) {
            var1 = this.f_21397231.f_90753719.getX();
            var2 = this.f_21397231.f_90753719.getY();
            var3++;
        }

        this.pos = new BlockPos(var1, var2, var3);
        return this.pos;
    }
}

