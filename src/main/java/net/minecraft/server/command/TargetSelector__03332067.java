package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__03332067 implements EntityFilter {
    TargetSelector__03332067(BlockPos var1, int var2, int var3, int var4, int var5) {
        this.f_73456336 = var1;
        this.f_74553968 = var2;
        this.f_02902109 = var3;
        this.f_82353966 = var4;
        this.f_00870844 = var5;
    }

    @Override
    public boolean apply(Entity var1) {
        int var2 = (int)var1.getSquaredDistanceToCenter(this.f_73456336);
        return (this.f_74553968 < 0 || var2 >= this.f_02902109) && (this.f_82353966 < 0 || var2 <= this.f_00870844);
    }
}

