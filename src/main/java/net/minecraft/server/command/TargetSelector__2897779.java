package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__2897779 implements Predicate {
    TargetSelector__2897779(int var1, int var2) {
        this.f_6934028 = var1;
        this.f_3917248 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = TargetSelector.wrapDegrees((int)Math.floor(var1.pitch));
        return this.f_6934028 > this.f_3917248 ? var2 >= this.f_6934028 || var2 <= this.f_3917248 : var2 >= this.f_6934028 && var2 <= this.f_3917248;
    }
}

