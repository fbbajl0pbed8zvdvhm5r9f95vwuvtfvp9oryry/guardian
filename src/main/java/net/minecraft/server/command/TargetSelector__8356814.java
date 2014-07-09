package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.scoreboard.team.AbstractTeam;

final class TargetSelector__8356814 implements Predicate {
    TargetSelector__8356814(String var1, boolean var2) {
        this.f_6282906 = var1;
        this.f_7983259 = var2;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        }

        LivingEntity var2 = (LivingEntity)var1;
        AbstractTeam var3 = var2.getScoreboardTeam();
        String var4 = var3 == null ? "" : var3.getName();
        return var4.equals(this.f_6282906) != this.f_7983259;
    }
}

