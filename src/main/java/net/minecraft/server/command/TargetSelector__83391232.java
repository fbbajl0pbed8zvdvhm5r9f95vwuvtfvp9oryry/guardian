package net.minecraft.server.command;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__83391232 implements Comparator {
    TargetSelector__83391232(BlockPos var1) {
        this.f_38551931 = var1;
    }

    public int compare(Entity var1, Entity var2) {
        return ComparisonChain.start().compare(var1.getSquaredDistanceTo(this.f_38551931), var2.getSquaredDistanceTo(this.f_38551931)).result();
    }
}

