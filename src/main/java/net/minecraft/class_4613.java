package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

final class class_4613 implements Predicate {
    class_4613(BlockPos var1, int var2, int var3, int var4, int var5) {
        this.field_11864 = var1;
        this.field_11865 = var2;
        this.field_11866 = var3;
        this.field_11867 = var4;
        this.field_11868 = var5;
    }

    public boolean apply(Entity var1) {
        int var2 = (int)var1.squaredDistanceToCenter(this.field_11864);
        return (this.field_11865 < 0 || var2 >= this.field_11866) && (this.field_11867 < 0 || var2 <= this.field_11868);
    }
}

