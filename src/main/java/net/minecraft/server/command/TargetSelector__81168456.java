package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class TargetSelector__81168456 implements EntityFilter {
    TargetSelector__81168456(int var1, int var2) {
        this.f_60024481 = var1;
        this.f_80596708 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.yaw));
        return this.f_60024481 > this.f_80596708 ? var2 >= this.f_60024481 || var2 <= this.f_80596708 : var2 >= this.f_60024481 && var2 <= this.f_80596708;
    }
}

