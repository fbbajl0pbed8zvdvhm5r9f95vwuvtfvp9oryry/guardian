package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;

class BlockPos__15871338__8920728 extends AbstractIterator {
    private BlockPos__Mutable pos;

    BlockPos__15871338__8920728(BlockPos__8243028 var1) {
        this.f_5663079 = var1;
        this.pos = null;
    }

    protected BlockPos__Mutable computeNext() {
        if (this.pos == null) {
            this.pos = new BlockPos__Mutable(this.f_5663079.f_6268752.getX(), this.f_5663079.f_6268752.getY(), this.f_5663079.f_6268752.getZ());
            return this.pos;
        }

        if (this.pos.equals(this.f_5663079.f_4202795)) {
            return (BlockPos__Mutable)this.endOfData();
        }

        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        if (var1 < this.f_5663079.f_4202795.getX()) {
            var1++;
        } else if (var2 < this.f_5663079.f_4202795.getY()) {
            var1 = this.f_5663079.f_6268752.getX();
            var2++;
        } else if (var3 < this.f_5663079.f_4202795.getZ()) {
            var1 = this.f_5663079.f_6268752.getX();
            var2 = this.f_5663079.f_6268752.getY();
            var3++;
        }

        BlockPos__Mutable.m_6071165(this.pos, var1);
        BlockPos__Mutable.m_0654535(this.pos, var2);
        BlockPos__Mutable.m_2514869(this.pos, var3);
        return this.pos;
    }
}

