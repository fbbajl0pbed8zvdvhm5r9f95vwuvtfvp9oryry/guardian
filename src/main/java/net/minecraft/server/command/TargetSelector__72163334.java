package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__72163334 implements Predicate {
    TargetSelector__72163334(int var1, int var2) {
        this.f_59114220 = var1;
        this.f_40783967 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.pitch));
        return this.f_59114220 > this.f_40783967 ? var2 >= this.f_59114220 || var2 <= this.f_40783967 : var2 >= this.f_59114220 && var2 <= this.f_40783967;
    }
}

