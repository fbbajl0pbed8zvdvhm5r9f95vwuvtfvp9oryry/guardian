package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class TargetSelector__03565308 implements EntityFilter {
    TargetSelector__03565308(String var1, boolean var2) {
        this.f_47346756 = var1;
        this.f_44705066 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        return var1.getName().equals(this.f_47346756) != this.f_44705066;
    }
}

