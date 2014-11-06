package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;

class BlockPos__15871338__62238112 extends AbstractIterator {
    private BlockPos__Mutable pos;

    BlockPos__15871338__62238112(BlockPos__15871338 var1) {
        this.f_06498827 = var1;
        this.pos = null;
    }

    protected BlockPos__Mutable computeNext() {
        if (this.pos == null) {
            this.pos = new BlockPos__Mutable(this.f_06498827.f_59417740.getX(), this.f_06498827.f_59417740.getY(), this.f_06498827.f_59417740.getZ());
            return this.pos;
        }

        if (this.pos.equals(this.f_06498827.f_39573323)) {
            return (BlockPos__Mutable)this.endOfData();
        }

        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        if (var1 < this.f_06498827.f_39573323.getX()) {
            var1++;
        } else if (var2 < this.f_06498827.f_39573323.getY()) {
            var1 = this.f_06498827.f_59417740.getX();
            var2++;
        } else if (var3 < this.f_06498827.f_39573323.getZ()) {
            var1 = this.f_06498827.f_59417740.getX();
            var2 = this.f_06498827.f_59417740.getY();
            var3++;
        }

        BlockPos__Mutable.m_34995308(this.pos, var1);
        BlockPos__Mutable.m_14139043(this.pos, var2);
        BlockPos__Mutable.m_39622554(this.pos, var3);
        return this.pos;
    }
}

