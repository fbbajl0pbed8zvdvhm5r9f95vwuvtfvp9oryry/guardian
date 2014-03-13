package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__1850345 implements Predicate {
    TargetSelector__1850345(int var1, int var2) {
        this.f_7426998 = var1;
        this.f_4997283 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.yaw));
        return this.f_7426998 > this.f_4997283 ? var2 >= this.f_7426998 || var2 <= this.f_4997283 : var2 >= this.f_7426998 && var2 <= this.f_4997283;
    }
}

