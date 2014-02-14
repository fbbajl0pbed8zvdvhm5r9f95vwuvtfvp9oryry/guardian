package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class TargetSelector__2897779 implements EntityFilter {
    TargetSelector__2897779(int var1, int var2) {
        this.f_6934028 = var1;
        this.f_3917248 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.pitch));
        return this.f_6934028 > this.f_3917248 ? var2 >= this.f_6934028 || var2 <= this.f_3917248 : var2 >= this.f_6934028 && var2 <= this.f_3917248;
    }
}

