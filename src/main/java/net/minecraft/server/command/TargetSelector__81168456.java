package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__81168456 implements Predicate {
    TargetSelector__81168456(int var1, int var2) {
        this.f_60024481 = var1;
        this.f_80596708 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.yaw));
        return this.f_60024481 > this.f_80596708 ? var2 >= this.f_60024481 || var2 <= this.f_80596708 : var2 >= this.f_60024481 && var2 <= this.f_80596708;
    }
}

