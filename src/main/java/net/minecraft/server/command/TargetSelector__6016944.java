package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__6016944 implements Predicate {
    TargetSelector__6016944(String var1, boolean var2) {
        this.f_2413632 = var1;
        this.f_2359013 = var2;
    }

    public boolean apply(Entity var1) {
        return var1.getName().equals(this.f_2413632) != this.f_2359013;
    }
}

