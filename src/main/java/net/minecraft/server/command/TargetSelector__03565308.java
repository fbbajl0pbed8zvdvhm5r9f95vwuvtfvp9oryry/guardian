package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class TargetSelector__03565308 implements Predicate {
    TargetSelector__03565308(String var1, boolean var2) {
        this.f_47346756 = var1;
        this.f_44705066 = var2;
    }

    public boolean apply(Entity var1) {
        return var1.getName().equals(this.f_47346756) != this.f_44705066;
    }
}

