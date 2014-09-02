package net.minecraft;

import com.google.common.collect.AbstractIterator;
import net.minecraft.util.math.BlockPos;

class class_4871 extends AbstractIterator {
    private BlockPos field_11438;

    class_4871(class_4870 var1) {
        this.field_11437 = var1;
        this.field_11438 = null;
    }

    protected BlockPos computeNext() {
        if (this.field_11438 == null) {
            this.field_11438 = this.field_11437.field_11435;
            return this.field_11438;
        }

        if (this.field_11438.equals(this.field_11437.field_11436)) {
            return (BlockPos)this.endOfData();
        }

        int var1 = this.field_11438.getX();
        int var2 = this.field_11438.getY();
        int var3 = this.field_11438.getZ();
        if (var1 < this.field_11437.field_11436.getX()) {
            var1++;
        } else if (var2 < this.field_11437.field_11436.getY()) {
            var1 = this.field_11437.field_11435.getX();
            var2++;
        } else if (var3 < this.field_11437.field_11436.getZ()) {
            var1 = this.field_11437.field_11435.getX();
            var2 = this.field_11437.field_11435.getY();
            var3++;
        }

        this.field_11438 = new BlockPos(var1, var2, var3);
        return this.field_11438;
    }
}

