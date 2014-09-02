package net.minecraft;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

final class class_4573 implements Comparator {
    class_4573(BlockPos var1) {
        this.field_11874 = var1;
    }

    public int compare(Entity var1, Entity var2) {
        return ComparisonChain.start().compare(var1.squaredDistanceTo(this.field_11874), var2.squaredDistanceTo(this.field_11874)).result();
    }
}

