package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;

final class TargetSelector__42505900 implements Predicate {
    TargetSelector__42505900(String var1, boolean var2) {
        this.f_65943908 = var1;
        this.f_56924661 = var2;
    }

    public boolean apply(Entity var1) {
        return Entities.is(var1, this.f_65943908) != this.f_56924661;
    }
}

