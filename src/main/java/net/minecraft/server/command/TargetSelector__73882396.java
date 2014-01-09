package net.minecraft.server.command;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__73882396 implements EntityFilter {
    TargetSelector__73882396(Map var1) {
        this.f_28211172 = var1;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;

        for (Entry var4 : this.f_28211172.entrySet()) {
            String var5 = (String)var4.getKey();
            boolean var6 = false;
            if (var5.endsWith("_min") && var5.length() > 4) {
                var6 = true;
                var5 = var5.substring(0, var5.length() - 4);
            }

            Scoreboard var7 = var2.getScoreboard();
            ScoreboardObjective var8 = var7.getObjective(var5);
            if (var8 == null) {
                return false;
            }

            ScoreboardScore var9 = var2.getScoreboard().getScore(var2.getName(), var8);
            int var10 = var9.get();
            if (var10 < (Integer)var4.getValue() && var6) {
                return false;
            }

            if (var10 > (Integer)var4.getValue() && !var6) {
                return false;
            }
        }

        return true;
    }
}

