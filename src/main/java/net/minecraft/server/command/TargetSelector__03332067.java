package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.BlockPos;

final class TargetSelector__03332067 implements EntityFilter {
    TargetSelector__03332067(BlockPos var1, int var2, int var3) {
        this.f_73456336 = var1;
        this.f_38713364 = var2;
        this.f_75064218 = var3;
    }

    @Override
    public boolean apply(Entity var1) {
        double var2 = var1.getSquaredDistanceTo(this.f_73456336);
        return (this.f_38713364 <= 0 || !(var2 < this.f_38713364)) && (this.f_75064218 <= 0 || !(var2 > this.f_75064218));
    }
}

