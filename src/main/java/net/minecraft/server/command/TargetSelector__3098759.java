package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__3098759 implements EntityFilter {
    TargetSelector__3098759(BlockPos var1, int var2, int var3) {
        this.f_2752496 = var1;
        this.f_8207519 = var2;
        this.f_6586375 = var3;
    }

    @Override
    public boolean apply(Entity var1) {
        double var2 = var1.getSquaredDistanceTo(this.f_2752496);
        return (this.f_8207519 <= 0 || !(var2 < this.f_8207519)) && (this.f_6586375 <= 0 || !(var2 > this.f_6586375));
    }
}

