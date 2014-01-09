package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__8356814 implements EntityFilter {
    TargetSelector__8356814(String var1, boolean var2) {
        this.f_6282906 = var1;
        this.f_7983259 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        AbstractTeam var3 = var2.getScoreboardTeam();
        String var4 = var3 == null ? "" : var3.getName();
        return var4.equals(this.f_6282906) != this.f_7983259;
    }
}

