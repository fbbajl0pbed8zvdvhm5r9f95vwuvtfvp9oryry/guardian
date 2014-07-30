package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;

final class TargetSelector__8752770 implements Predicate {
    TargetSelector__8752770(String var1, boolean var2) {
        this.f_8081845 = var1;
        this.f_9405457 = var2;
    }

    public boolean apply(Entity var1) {
        return Entities.is(var1, this.f_8081845) != this.f_9405457;
    }
}

