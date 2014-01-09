package net.minecraft.server.command;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__1522442 implements Comparator {
    TargetSelector__1522442(BlockPos var1) {
        this.f_7660672 = var1;
    }

    public int compare(Entity var1, Entity var2) {
        return ComparisonChain.start().compare(var1.getSquaredDistanceTo(this.f_7660672), var2.getSquaredDistanceTo(this.f_7660672)).result();
    }
}

