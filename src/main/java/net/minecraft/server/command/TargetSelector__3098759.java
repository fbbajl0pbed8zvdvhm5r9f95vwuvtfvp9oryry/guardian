package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__3098759 implements EntityFilter {
    TargetSelector__3098759(BlockPos var1, int var2, int var3, int var4, int var5) {
        this.f_2752496 = var1;
        this.f_1253206 = var2;
        this.f_9893741 = var3;
        this.f_2769288 = var4;
        this.f_1100742 = var5;
    }

    @Override
    public boolean apply(Entity var1) {
        int var2 = (int)var1.getSquaredDistanceToCenter(this.f_2752496);
        return (this.f_1253206 < 0 || var2 >= this.f_9893741) && (this.f_2769288 < 0 || var2 <= this.f_1100742);
    }
}

